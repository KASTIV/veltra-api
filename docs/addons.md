# Addony Veltry

Addon to mod Fabric, który rozszerza Veltrę. Jeden plik JAR może dodać kilka modułów, własne komendy i zasoby. W ClickGUI każdy moduł społeczności ma oznaczenie **ADDON** obok nazwy.

## Instalacja

1. Przygotuj profil Minecraft **1.21.11** z Fabric Loader **0.19.2**, Fabric API **0.141.3+1.21.11** i wydaniem Veltry obsługującym API 1.
2. Zamknij grę. Do katalogu `mods` tego profilu skopiuj plik addonu, np. `sky-demo-1.0.0.jar`. Bibliotekę API dostarcza Veltra. Plik z końcówką `-dev.jar` służy wyłącznie do kompilacji.
3. Uruchom grę i wejdź do świata. Wpisz `.addon list`. Oczekiwany status dla `sky_demo` to `OK`.
4. Otwórz Render i włącz **SkyPanel** oraz **SkyRing**. Panel pokazuje ikonę i napis. Pierścień najlepiej widać w widoku trzecioosobowym. Zmień promień i przełącz Glow, żeby porównać efekt shadera.

**Zaufanie do autora ma znaczenie.** JAR uruchamia kod Java z uprawnieniami gry. Może korzystać z plików i sieci. Wyłączenie modułu w GUI nie blokuje kodu samego moda Fabric. Aby całkowicie usunąć addon, zamknij grę i usuń jego JAR z profilu.

## Komendy

Użyj bieżącego prefiksu klienta. Domyślnie jest nim kropka.

| Komenda | Działanie |
| --- | --- |
| `.addon list` | Pokazuje wykryte rozszerzenia i ich stan. |
| `.addon info sky_demo` | Wyświetla wersję, autorów i nazwy modułów. |
| `.addon folder sky_demo` | Wypisuje ścieżkę danych na czacie. |
| `.addon disable sky_demo` | Wyłącza moduły i wstrzymuje ich obsługę przez Veltrę. |
| `.addon enable sky_demo` | Pozwala ponownie włączać moduły. Wybierz je w GUI. |
| `.sky` | Przełącza SkyPanel. To komenda z przykładowego addonu. |

Blokada całego addonu działa do restartu. Stan poszczególnych modułów i bindy zapisuje konfiguracja klienta.

## Pierwszy projekt

Pobierz repozytorium veltra-api i otwórz katalog z plikiem `build.gradle` w IntelliJ IDEA. Ustaw JDK 21 jako Gradle JVM. Pierwsze uruchomienie pobiera Gradle, Loom, Minecraft i mapowania Yarn. Do kompilacji wystarczą pliki z repozytorium.

```powershell
.\gradlew.bat clean build
```

Na Linuksie lub macOS użyj `sh gradlew clean build`. W katalogu `build/libs` znajdziesz addon dla gracza oraz bibliotekę deweloperską. Do testu użyj pełnego profilu Veltry. Sam szablon nie zawiera klienta.

### Zmień przykład w swój addon

1. Zmień nazwę archiwum, grupę i wersję w `build.gradle`. Zaktualizuj również wersję w `src/main/resources/fabric.mod.json`.
2. Zastąp klasę przykładu plikiem `src/main/java/example/CompassAddon.java` z kodem poniżej.
3. W metadanych ustaw własne ID, nazwę, autora i pełną nazwę klasy. Zachowaj klucz `veltra-addon`. Każdy mod deklaruje jeden taki punkt wejścia.
4. Przenieś swoje zasoby do `src/main/resources/assets/compass_demo/`. Usuń nieużywane zasoby przykładu. Zbuduj projekt, skopiuj produkcyjny JAR do profilu i uruchom grę ponownie.

```json
{
  "schemaVersion": 1,
  "id": "compass_demo",
  "name": "Compass Demo",
  "authors": ["Twoja nazwa"],
  "version": "1.0.0",
  "environment": "client",
  "entrypoints": { "veltra-addon": ["example.CompassAddon"] },
  "depends": { "veltra": "*", "minecraft": "1.21.11", "fabricloader": ">=0.19.2", "java": ">=21" }
}
```

```java
package example;

import eu.veltra.api.Addon;
import net.minecraft.client.MinecraftClient;

public final class CompassAddon implements Addon {
    public int apiVersion() { return VERSION; }

    public void onLoad(Context ctx) {
        var compass = ctx.module("MyCompass", "Kierunek patrzenia", Category.RENDER);
        var tint = compass.color("Kolor", 0xff80eaff);
        var pos = compass.drag("Pozycja", 20, 50, 90, 14);
        compass.onHud(hud -> {
            var mc = MinecraftClient.getInstance();
            if (mc.player == null) return;
            var xy = pos.get();
            String direction = mc.player.getHorizontalFacing().asString();
            hud.draw().drawText(mc.textRenderer, direction,
                (int)xy.x, (int)xy.y, tint.get(), true);
        });
        ctx.command("compass", "compass", "Przełącz kompas", args -> {
            compass.enabled(!compass.enabled());
            ctx.message("MyCompass " + compass.enabled());
        });
    }
}
```

Po wpisaniu `.compass` w świecie zobaczysz kierunek patrzenia. W Render znajdziesz moduł MyCompass z ustawieniem koloru.

## Moduły i ustawienia

Wywołuj `ctx.module(name, description, category)` w `onLoad`. Kategoria jest obowiązkowa. Użyj `COMBAT`, `MOVEMENT`, `PLAYER`, `RENDER` lub `OTHER` dla zakładki Misc. Możesz dodać wiele modułów w różnych kategoriach.

Nazwy modułów i komend muszą być unikalne w swoich rejestrach niezależnie od wielkości liter. Używaj od 1 do 48 znaków ASCII. Dozwolone są litery, cyfry, podkreślenie i myślnik poza pierwszą pozycją. Komendę rejestruj bez prefiksu. Parametr `args` zawiera kolejne słowa po nazwie komendy.

Każde ustawienie zwraca `Supplier`. Czytaj bieżącą wartość przez `.get()` wewnątrz zdarzenia. Wartość odczytana jednorazowo podczas startu nie odzwierciedli zmian użytkownika.

| Metoda modułu | Wynik po wywołaniu get() |
| --- | --- |
| `toggle("Ikona", true)` | Boolean |
| `slider("Promień", 1.5f, .5f, 4, .1f)` | Float. Parametry to wartość, minimum, maksimum i dodatni krok. |
| `mode("Styl", "Sky", "Veltra")` | String. Pierwszy wariant jest domyślny. |
| `color("Kolor", 0xff78dfff)` | Integer w formacie AARRGGBB. |
| `text("Tytuł", "Sky")` | String |
| `drag("Pozycja", 12, 32, 75, 20)` | Kopia Vector2f. Ostatnie dwa argumenty określają obszar przeciągania. |

W obrębie modułu nadaj każdej opcji inną etykietę. Profil zapisuje moduł pod kluczem `id:nazwa`, np. `sky_demo:SkyRing`. Zmiana ID, nazwy lub etykiet zmienia klucze odczytu. Własne pliki zapisuj w `ctx.data()`, np. `ctx.data().resolve("presets.json")`. Katalog powstaje przy ładowaniu. Serializację dodatkowych danych zapewnia autor.

## Zdarzenia i cykl życia

- `apiVersion()` zwraca stałą VERSION z czasu kompilacji. Host API 1 pomija inne wersje.
- `onLoad(ctx)` rejestruje moduły i komendy przed wczytaniem profilu. Gracz, świat i renderer mogą jeszcze nie istnieć.
- `module.onEnable` i `module.onDisable` przyjmują Runnable. Stan można sprawdzić przez `enabled()` i zmienić przez `enabled(boolean)`.
- `onTick` wykonuje zadanie w rytmie klienta. `onKey` przekazuje kod klawisza. `onHud` i `onWorld` działają w czasie renderowania. Dla każdego rodzaju zdarzenia moduł przechowuje jeden callback. Kolejna rejestracja go zastępuje.
- `onReload()` reaguje na przeładowanie zasobów. `onUnload()` służy do zwolnienia zasobów przy zamykaniu klienta. Przeładowanie paczek nie wymienia kodu JAR.
- Unikaj operacji dyskowych i sieciowych w renderowaniu. Sprawdzaj dostępność świata i gracza. Zmiany stanu gry wykonuj na wątku klienta.

## RotationManager

Steruj obrotem gracza przez `ctx.rotations()`. Do kompilacji wystarczy **Veltra API 1.1.0**. W grze potrzebujesz wydania Veltry z obsługą RotationManagera.

### Obrót o 45°

Wklej przykład do `onLoad(Context ctx)` i wpisz `.turn` w świecie. Komenda wysyła jedno żądanie obrotu. Kamera pozostaje niezależna w domyślnym trybie.

```java
var rotations = ctx.rotations();
ctx.command("turn", "turn", "Turn 45°", args -> {
    var view = rotations.player();
    boolean accepted = rotations.update(
        view.yaw() + 45, view.pitch(), 45, 10, 4, 1
    );
    ctx.message(accepted ? "OK" : "Busy");
});
```

### Parametry obrotu

`update(yaw, pitch, speed, returnSpeed, timeout, priority)` przyjmuje docelowe kąty w stopniach, maksymalny krok obrotu i powrotu, czas oczekiwania w tickach i priorytet. Pitch musi mieścić się w zakresie od −90° do 90°. Obie prędkości muszą być dodatnie, a timeout i priorytet nieujemne.

`true` oznacza przyjęcie żądania. Każde wywołanie wykonuje jeden krok. Aby kontynuować płynny obrót, ponawiaj żądanie w `onTick` ze stałym celem. Wyższy priorytet blokuje niższy. Przy równych priorytetach ostatnie żądanie przejmuje sterowanie.

Pełny wariant `update(yaw, pitch, yawSpeed, pitchSpeed, yawReturnSpeed, pitchReturnSpeed, timeout, priority, clientRotation)` rozdziela prędkości osi. Przy starcie ze stanu spoczynku `clientRotation = true` pomija włączenie niezależnej kamery.

### Odczyt i anulowanie

- `player()` i `camera()` zwracają kąty gracza i kamery. Odczytasz je przez `yaw()` i `pitch()`. W Sky Demo sprawdzisz kamerę komendą `.skyview`.
- `isRotating()` i `priority()` opisują wspólny stan klienta. `isOwner()` sprawdza, czy ostatnie aktywne żądanie należy do Twojego addonu.
- `cancel()` zwalnia tylko własne żądanie bez płynnego powrotu. Wszystkie moduły jednego addonu współdzielą menedżer.

Korzystaj z API na wątku klienta w załadowanym świecie. Własny projekt Loom może użyć `compileOnly files('libs/veltra-api-1.1.0-dev.jar')`. Nie dołączaj klas API do JAR-a addonu.

## HUD i fonty

`hud.draw()` udostępnia DrawContext, a `hud.delta()` postęp ticka. Metody `rect(x,y,w,h,argb,radius)`, `blur(x,y,w,h,alpha,tint)` i `texture(id,x,y,w,h,tint)` rysują tło, rozmycie i grafikę. Biały tint 0xffffffff zachowuje kolory tekstury. Użyj `ctx.asset("textures/star.png")` dla pliku `assets/<id>/textures/star.png`.

Minecraft obsługuje definicje fontów w `font/*.json`. Przykład `sky_demo:stars` mapuje znak ★ na teksturę. Dla renderera MSDF Veltry przygotuj parę `fonts/title.json` i `fonts/title.png` w formacie atlasu MSDF. Wywołaj `hud.msdf(ctx.asset("title"), "Hello", 10, 10, 12, 0xffffffff)`. Zwróć uwagę na różnicę między katalogami font i fonts.

## Świat 3D i GLSL

`frame.line(a,b,argb,width)` przyjmuje dwa Vec3d w świecie. Kamera jest odejmowana automatycznie. Pozycję gracza interpoluj przez `player.getLerpedPos(frame.delta())`. Przy własnych obliczeniach masz dostęp do `frame.camera()` i `frame.matrices()`. Obiektów klatki nie przechowuj po zakończeniu callbacku.

`frame.quad(ctx.asset("core/halo"), a,b,c,d,argb)` rysuje czworokąt z własnym shaderem. Podaj narożniki kolejno po obwodzie. Host przypisuje UV (0,0), (1,0), (1,1), (0,1). Pipeline używa POSITION_TEXTURE_COLOR, mieszania przezroczystości, bez zapisu głębi i bez odrzucania tylnej strony.

- `shaders/core/halo.vsh` otrzymuje Position, UV0 i Color. Przekształca pozycję macierzami ProjMat i ModelViewMat.
- `shaders/core/halo.fsh` wylicza odległość od środka UV. Zmień 0.17 w smoothstep, aby zmienić szerokość poświaty.
- Dla innych formatów wierzchołków lub dodatkowych uniformów użyj własnego pipeline Minecrafta. Sam plik GLSL nie uruchamia efektu.

## Dźwięki i inne zasoby

`assets/sky_demo/sounds.json` wiąże zdarzenie `sky_demo:chime` z `sounds/chime.ogg`. Odtwarzanie możesz podłączyć w onEnable, gdy istnieje gracz. W świecie z uprawnieniami do komend sprawdzisz zasób przez `/playsound sky_demo:chime master @s`. Tłumaczenia Minecrafta umieszczaj w `lang/pl_pl.json` i `lang/en_us.json`. Nazwy przekazane bezpośrednio do modułu pozostają stałe.

## Publikacja i diagnostyka

Uruchom czysty build, sprawdź wersję w metadanych i przetestuj JAR razem z Veltrą. W opisie wydania podaj wersję Minecrafta, API, wymagane zależności, komendy i listę modułów. Nie dołączaj klas eu.veltra.api do moda. Jeśli masz własny projekt Loom z tym samym Yarn, dodaj bibliotekę deweloperską przez `compileOnly files('libs/veltra-api-1.1.0-dev.jar')`.

| Objaw | Co sprawdzić |
| --- | --- |
| Brak na liście | Profil, plik fabric.mod.json w głównym katalogu JAR, klucz veltra-addon, wersję Veltry i pełną nazwę klasy. |
| Unsupported API | Użyj SDK zgodnego z wersją klienta i przebuduj projekt. |
| Load failed | W logs/latest.log wyszukaj Veltra/Addons i ID. Sprawdź konstruktory, powtórzone nazwy i zakresy suwaków. |
| Error in hud lub world | Host wstrzymał addon po błędzie. Odczytaj stos wyjątku, popraw kod i wymień JAR po zamknięciu gry. |
| Brak tekstury | Sprawdź małe litery w ścieżce i zgodność namespace z ID moda. |
| NoSuchMethodError | Sprawdź wersję gry i czy do profilu trafił wynik remapJar z build/libs. |

Obsługa błędów obejmuje wywołania przez API Veltry. Własne Mixiny, bezpośrednie zdarzenia Fabric i błędy kompilacji shaderów mogą wpłynąć na cały proces gry.
