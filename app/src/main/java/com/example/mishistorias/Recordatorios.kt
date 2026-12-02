package com.example.mishistorias

import android.Manifest
import android.app.Activity
import android.app.AlarmManager
import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

// =====================================================================
// RECORDATORIOS
// cada 5 minutos sale una notificacion NORMAL de android (la de la barra de arriba del celular)
// para que vuelvas a la app. Funciona con una alarma: cuando suena, manda la notificacion y
// programa la siguiente (y asi se va encadenando para siempre, aunque la app este cerrada)
// tambien lleva la cuenta de cuanto tiempo llevas en la app (eso lo enseña el contador de Ajustes)
// =====================================================================
object Recordatorios {

    const val CADA_CUANTO = 5 * 60 * 1000L // 5 minutos en milisegundos
    private const val CANAL = "recordatorios"
    private const val ID_NOTIFICACION = 505

    // los mensajes, sale uno al azar cada vez para que no sea siempre el mismo
    private val mensajes = listOf(
        "Vuelve a la aplicación, tus personajes y tus historias te esperan",
        "Tus personajes te extrañan... ¿qué les va a pasar ahora?",
        "Tu historia se quedó a medias, ¡ven a seguirle!",
        "El mapa de relaciones está esperando nuevas conexiones",
        "¿Ya le pusiste foto a todos tus personajes? Ven a revisarlos",
        "Tienes ideas nuevas? Apúntalas en Mis Historias antes de que se te olviden"
    )

    // esto es lo que se llama desde MainActivity
    fun activar(actividad: Activity) {
        crearCanal(actividad)
        contarTiempo(actividad)
        // desde android 13 hay que pedir permiso para mandar notificaciones
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(actividad, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(actividad, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 505)
        }
        // si ya habia una alarma puesta no la muevo, si no cada vez que abres la app se reiniciaria la cuenta
        if (!yaHayUnoProgramado(actividad)) {
            programarSiguiente(actividad)
        }
    }

    fun programarSiguiente(context: Context) {
        val cuando = System.currentTimeMillis() + CADA_CUANTO
        // lo guardo para que el contador de la pantalla sepa cuanto falta
        prefs(context).edit().putLong("siguiente", cuando).apply()

        val alarmas = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = intentAlarma(context, PendingIntent.FLAG_UPDATE_CURRENT)!!
        // la exacta es para que llegue justo a los 5 min (la normal android la retrasa a veces hasta 3 min mas)
        if (Build.VERSION.SDK_INT < 31 || alarmas.canScheduleExactAlarms()) {
            alarmas.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cuando, pi)
        } else {
            alarmas.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cuando, pi)
        }
    }

    // cuantos segundos faltan para el siguiente recordatorio (lo usa el contador de Ajustes)
    fun segundosParaElSiguiente(context: Context): Long {
        val siguiente = prefs(context).getLong("siguiente", 0L)
        val faltan = (siguiente - System.currentTimeMillis()) / 1000
        return if (faltan < 0) 0 else faltan
    }

    // para el contador de Ajustes: si estan prendidas las notificaciones de la app
    fun notificacionesPermitidas(context: Context): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled()

    // ---------- tiempo en la app ----------
    private var msEnApp = 0L
    private var desdeCuando = 0L // 0 = ahorita la app no esta en pantalla
    private var yaContando = false

    fun segundosEnApp(): Long {
        val extra = if (desdeCuando > 0L) SystemClock.elapsedRealtime() - desdeCuando else 0L
        return (msEnApp + extra) / 1000
    }

    // solo cuenta mientras la app esta en pantalla (si la minimizas se pausa)
    private fun contarTiempo(actividad: Activity) {
        if (yaContando) return // si giras la tablet onCreate se vuelve a llamar, no lo registro dos veces
        yaContando = true
        desdeCuando = SystemClock.elapsedRealtime()
        actividad.application.registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
            override fun onActivityResumed(activity: Activity) {
                if (desdeCuando == 0L) desdeCuando = SystemClock.elapsedRealtime()
            }
            override fun onActivityPaused(activity: Activity) {
                if (desdeCuando > 0L) {
                    msEnApp += SystemClock.elapsedRealtime() - desdeCuando
                    desdeCuando = 0L
                }
            }
            // estos no los ocupo pero hay que ponerlos
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
            override fun onActivityStarted(activity: Activity) {}
            override fun onActivityStopped(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        })
    }

    fun mostrarNotificacion(context: Context) {
        // si no dio permiso pues no se puede, nomas no hago nada
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return

        crearCanal(context)
        // al tocar la notificacion se abre la app (si ya estaba abierta nomas la trae al frente)
        val abrir = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val piAbrir = PendingIntent.getActivity(context, 0, abrir, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

        // el nombre lo saco de los mismos ajustes donde se guarda en la pantalla de inicio
        val usuario = context.getSharedPreferences("ajustes", Context.MODE_PRIVATE).getString("usuario", "") ?: ""
        val titulo = if (usuario.isBlank()) "Mis Historias" else "¡Hola, $usuario!"
        val mensaje = mensajes.random()

        val notificacion = NotificationCompat.Builder(context, CANAL)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setColor(0xFF91312B.toInt()) // el vino de la app
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setStyle(NotificationCompat.BigTextStyle().bigText(mensaje)) // para que no se corte si es largo
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(piAbrir)
            .setAutoCancel(true)
            .build()

        // siempre el mismo id, asi la nueva reemplaza a la vieja y no se te llena la barra
        NotificationManagerCompat.from(context).notify(ID_NOTIFICACION, notificacion)
    }

    private fun crearCanal(context: Context) {
        // los canales solo existen de android 8 para arriba
        if (Build.VERSION.SDK_INT >= 26) {
            val canal = NotificationChannel(CANAL, "Recordatorios", NotificationManager.IMPORTANCE_HIGH)
            canal.description = "Te recuerda cada 5 minutos que vuelvas a tus historias"
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(canal) // si ya existe no pasa nada
        }
    }

    private fun yaHayUnoProgramado(context: Context): Boolean {
        val siguiente = prefs(context).getLong("siguiente", 0L)
        // FLAG_NO_CREATE regresa null si la alarma ya no existe (por ejemplo si reiniciaron el celular)
        return siguiente > System.currentTimeMillis() && intentAlarma(context, PendingIntent.FLAG_NO_CREATE) != null
    }

    private fun intentAlarma(context: Context, flag: Int): PendingIntent? {
        val intent = Intent(context, AlarmaRecordatorio::class.java)
        return PendingIntent.getBroadcast(context, 0, intent, flag or PendingIntent.FLAG_IMMUTABLE)
    }

    private fun prefs(context: Context) = context.getSharedPreferences("recordatorios", Context.MODE_PRIVATE)
}

// esta es la que "suena" cada 5 minutos
class AlarmaRecordatorio : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Recordatorios.mostrarNotificacion(context)
        Recordatorios.programarSiguiente(context) // y dejo puesta la que sigue
    }
}

// si apagan y prenden el celular (o se actualiza la app) las alarmas se borran, aqui las vuelvo a poner
class ArranqueCelular : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            Recordatorios.programarSiguiente(context)
        }
    }
}
