# GameVault
**Dein Radar für unentdeckte Gaming-Perlen.**

GameVault ist eine App für alle Gaming-Enthusiasten, die abseits des Mainstreams nach besonderen Spielerlebnissen suchen.  
Sie hilft dir dabei, spannende Spiele zu entdecken, den Überblick über kommende Veröffentlichungen zu behalten und deine persönliche Wunschliste zu verwalten.

Die App richtet sich an Gamer, die von der Flut an Neuerscheinungen auf großen Plattformen überfordert sind und gezielt nach kreativen und innovativen Titeln suchen.  
GameVault löst das Problem, hochwertige Spiele zu finden, die oft im Marketing-Lärm der großen Blockbuster untergehen.  
Im Gegensatz zu allgemeinen Game-Datenbanken legt unsere App den Fokus ausschließlich auf die Gaming-Szene und bietet eine kuratierte und übersichtliche Erfahrung.

---

## 🎨 Design
Hier sind einige Screenshots der App, die die wichtigsten Ansichten zeigen:

<p>
  <img src="./img/screen1.png" width="200" style="display: inline-block; margin-right: 10px;" alt="Screenshot der Hauptansicht mit Spielelisten">
  <img src="./img/screen2.png" width="200" style="display: inline-block; margin-right: 10px;" alt="Screenshot der Detailansicht eines Spiels">
  <img src="./img/screen3.png" width="200" style="display: inline-block;" alt="Screenshot der persönlichen Watchlist">
</p>


---

## ✨ Features
- [x] Durchsuchen von Listen mit neuen und beliebten Spielen
- [x] Suchfunktion mit Filtern (z.B. nach Genre, Plattform)
- [x] Detailansicht für jedes Spiel mit Beschreibung, Screenshots, Trailern und Release-Datum
- [x] Hinzufügen und Entfernen von Spielen zu einer persönlichen Watchlist
- [ ] Anzeige von News und Artikeln rund um die Gaming Szene
- [x] Push-Notifications, wenn ein Spiel auf der Watchlist veröffentlicht wird
- [ ] Cache Integrieren sodass nicht immer erst die API gerufen werden muss

---

## ⚙️ Technischer Aufbau

### Projektaufbau
Die App ist nach der **MVVM (Model-View-ViewModel)** Architektur aufgebaut, um eine klare Trennung zwischen der Benutzeroberfläche (Views), den Funktionen (ViewModels) und den Daten (Models) zu gewährleisten.

- **Repository Pattern**: Abstraktion der Datenquellen (Netzwerk oder lokale DB)
- **Dependency Injection**: Mit **Koin** für saubere Verwaltung und bessere Testbarkeit, damit wir ViewModels injizieren können.
- **Navigation**: Mit der **Jetpack Navigation Component** umgesetzt

### Datenspeicherung
Die persönliche Watchlist des Nutzers wird in **Firestore** gespeichert und in den Cache geladen sodass die Watchlist auch Offline verfügbar ist.

### API Calls
Alle Spieldaten (Informationen, Bilder, Trailer etc.) werden von der **[RAWG.io API](https://api.rawg.io/docs/)** bezogen.

- **Retrofit** für Netzwerk-Anfragen
- **Moshi** für JSON-Parsing

### 3rd-Party Frameworks
- **Koin**: Dependency Injection
- **Retrofit & Moshi**: Netzwerkkommunikation & JSON-Parsing
- **Kotlin Coroutines & Flow**: Asynchrone Programmierung
- **Coil**: Laden & Cachen von Bildern
- **Jetpack Navigation**: Screen-Navigation

---

## 🚀 Ausblick
Geplante Features für zukünftige Versionen:

- [ ] User-Bewertungen und Kommentare
- [ ] "Ähnliche Spiele"-Sektion auf der Detailseite