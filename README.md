# Veltra API

Publiczne API 1 i szablon rozszerzenia do Veltry na Minecraft 1.21.11. Projekt działa niezależnie od źródeł klienta.

[Dokumentacja i pierwszy addon](docs/addons.md) · [Interfejs Java](src/api/java/eu/veltra/api/Addon.java) · [Sky Demo](src/main/java/example/SkyDemo.java) · [Metadane Fabric](src/main/resources/fabric.mod.json)

## Uruchom przykład

1. Zainstaluj JDK 21. Otwórz projekt jako Gradle w katalogu zawierającym ten README.
2. Uruchom `.\gradlew.bat clean build` w PowerShell lub `sh gradlew clean build` w terminalu Linux/macOS.
3. Umieść **build/libs/sky-demo-1.0.0.jar** obok Veltry z API 1 i Fabric API w katalogu mods. Uruchom grę z Fabric Loader 0.19.2.
4. W świecie wpisz `.addon info sky_demo`. W Render włącz SkyRing i SkyPanel. Zmień kolor, etykietę i promień. Komenda `.sky` przełącza panel.

## Zawartość

- **SkyPanel** pokazuje przeciągany HUD z grafiką PNG i ustawieniami.
- **SkyRing** rysuje linie w świecie i poświatę za pomocą własnej pary shaderów GLSL.
- **assets/sky_demo** zawiera także przykładową czcionkę bitmapową i dźwięk OGG.
- **build/libs/veltra-api-1.1.0-dev.jar** służy do compileOnly we własnym projekcie Yarn 1.21.11+build.5. Szablon kompiluje API bezpośrednio ze źródeł i automatycznie wyklucza je z JAR-a addonu.

## RotationManager

[RotationManager](src/api/java/eu/veltra/api/RotationManager.java) jest dostępny przez `ctx.rotations()` od SDK 1.1.0. Do kompilacji wystarczy SDK. W grze użyj Veltry z obsługą rotacji addonów. Komenda `.skyview` pokazuje kąty kamery. [Przykład i parametry](https://veltragossaclient.pl/#addons-rotation).

## Własne wydanie

Zmień identyfikator, metadane, pakiet, klasę wejściową, nazwę archiwum i katalog zasobów. Zachowaj kontrakt z src/api/java. Opublikuj zremapowany JAR i opisz wymagane wersje. Instaluj tylko zaufane mody Java.

Dokumentacja dla strony jest dostępna na strone veltragossy [CLICK](https://veltragossaclient.pl/#addons).
