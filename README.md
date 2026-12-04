# Salidas Nueva

Aplicación Android que muestra las tarjetas de las salidas a dar discursos de los
oradores de la congregación, y las comparte con el orador por WhatsApp.

Al abrirla descarga sola la hoja «Salidas» de Google Sheets (lectura con la liga)
y muestra las tarjetas actualizadas, sin elegir ningún archivo. Si no hay
conexión, vuelve a leer el Excel elegido antes, si hay uno.

- Deslizar a los lados: navegar entre las tarjetas del orador.
- Tocar la tarjeta central: ampliar o reducir.
- Jalar hacia arriba: preguntar en qué formato enviar la tarjeta que se ve —
  JPG, PNG o PDF (en PDF la liga de ubicación sale como texto completo para
  copiarla o abrirla); también se puede enviar todo el mazo del orador en
  PDF (una tarjeta por página) o en JPEG (una imagen por tarjeta).
- Botón Compartir: envía el mazo completo en un solo PDF.
- Botón Actualizar: vuelve a descargar la hoja.

## Compilar

Se necesita Android SDK con plataforma 35 y build-tools 35.0.0, Java y ECJ:

```sh
export ANDROID_SDK_ROOT=/ruta/al/android-sdk
export ECJ_JAR=/ruta/a/ecj-3.38.0.jar
./build.sh
```

El script compila el código, arma el APK, lo alinea y lo firma, y deja el
archivo `Salidas_Nueva_3_10.apk` en esta carpeta.

## Firma

La llave de firma **no está en este repositorio**. Cada quien compila con su
propia llave: coloque su archivo `.p12` y la contraseña en una carpeta
`firma/` (archivo `salidas.p12` y `firma/password.txt`), como espera
`build.sh`. No suba nunca la llave privada ni su contraseña al repositorio.

## Ícono

El ícono (`res/mipmap/icon.png`) no se subió con el resto del código porque
la herramienta de subida no transfiere archivos binarios. Para compilar,
súbalo por la página web de GitHub a `res/mipmap/icon.png`.
