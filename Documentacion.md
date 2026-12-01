# Mis Historias

App para organizar historias (como para escribir una serie, un cómic o un libro): cada historia es una carpeta con su fecha, foto, descripción, personajes, galería del mundo y un mapa de relaciones entre personajes.

Hecha en **Kotlin + Jetpack Compose** siguiendo los diseños de Figma (claro, oscuro, daltonismo y tablet).

## Pantallas

| Pantalla | Qué hace |
|---|---|
| Inicio | Sale el sello y "Bienvenid@". El sello se estira y se despliega el papelito para poner tu nombre. Al darle *Iniciar* todo se desliza hacia arriba. |
| Historias | Las historias son carpetas. Tocar = se gira la carpeta y se abre. Dejar apretado = cambiar nombre o borrar. El ícono de hoja con + crea una nueva. |
| Detalle de historia | Barras que se despliegan (una a la vez): Fecha elaboración (calendario), Foto Historia (galería o cámara), Descripción (se edita tocándola), Personajes (te manda a su pantalla) y Galería Mundo (fotos del mundo, tocar = ver en grande, dejar apretado = borrar). |
| Personajes | Credenciales con el color del personaje al 50%. *Más información* despliega la credencial para editarla. Si no hay personajes sale nomas el botón + para crear. |
| Crear | Foto, historia, género ♂/♀, fecha, nombre, color asignado, biografía y personalidad. |
| Mapa | Con la flechita ^ (o deslizando hacia arriba) sale la bandeja con los personajes; al tocar uno aparece en el mapa y se arrastra con el dedo. Tocando dos fichas se escoge la relación (amigos, familia, pareja, aliados, mentor, rivales, enemigos u otra) y se dibuja la rayita. Rivales/enemigos van punteados. Dejar apretada una ficha = ver info o quitarla del mapa. |
| Ajustes | Modo oscuro, Daltonismo, Color fondo (color de la hoja) y Ayuda. Se aplican al darle *Guardar cambios*. |

La barra de abajo es igual que en el figma: izquierda = Mapa, el sello = Historias, engrane = Ajustes.

## Modos

- **Oscuro:** la hoja se pone gris oscuro y las letras crema (como el figma oscuro). La primera vez agarra lo que tenga el celular.
- **Daltonismo:** la piel, el sello y la carpeta se pasan por una matriz de color que junta rojo y verde (queda verde olivo como el figma de daltonismo). Los colores de los personajes cambian a una paleta que se distingue mejor (Okabe-Ito) y siempre se escribe el nombre del color, para no depender solo de verlo. En el mapa las relaciones malas van punteadas.
- **Tablet:** si la pantalla mide 600dp o más se usa el diseño de tablet (horizontal): carpetas en más columnas, personajes en 2 columnas, el formulario de crear en 2 columnas, etc. En celular se queda vertical.

## Cómo se guardan los datos

```
Pantallas (Compose)  --eventos-->  HistoriasViewModel  --corrutinas (IO)-->  HistoriasDao (Room)  -->  SQLite (mis_historias.db)
      ^                                   |
      +------------ Flow / StateFlow -----+
```

- **Room** con 4 tablas: `historias`, `personajes`, `fotos_mundo` y `relaciones`. Si se borra una historia se borra todo lo suyo (CASCADE).
- Las fotos se copian a la carpeta privada de la app (`files/fotos`) porque el link de la galería deja de servir después.
- Los ajustes y el nombre del usuario van en **SharedPreferences** (`Preferencias.kt`).

## Animaciones y gestos

- Sello que aparece rebotando y girando, papelito que se despliega, pantalla que se desliza hacia arriba, campo que tiembla si no pones nombre.
- Carpeta que se gira al abrirla y hoja que se "despliega" al entrar al detalle.
- Barras y credenciales que se abren con `AnimatedVisibility` y la flechita que gira.
- Botones que se hacen chiquitos al apretarlos, palomitas de ajustes que crecen.
- En el mapa: arrastrar fichas (`detectDragGestures`), tocar/mantener (`detectTapGestures`), deslizar la barra para sacar la bandeja, y la manita que enseña cómo arrastrar.

## Archivos

- `MainActivity.kt` – navegación entre pantallas
- `Pantallas.kt` – inicio, historias y detalle
- `Personajes.kt` – lista de credenciales y crear personaje
- `Mapa.kt` – el mapa de relaciones
- `Ajustes.kt` – ajustes y ayuda
- `Cosas.kt` – cosas que se repiten (marco de piel, hoja con puntitos, botones, fotos, colores de cada modo)
- `HistoriasViewModel.kt`, `Preferencias.kt`, carpeta `datos/` (Room)
- Fuentes del figma en `res/font` (Jacquard 24, Jaini Purva, Itim; son de Google Fonts)
