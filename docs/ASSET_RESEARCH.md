# Herkules-LW — Bildrecherche und Asset-Entscheidung

_Last updated: 2026-12-14_

## Zielbild
Das Produktionsmotiv ist ein echtes, hochauflösendes Foto des Herkules-Ensembles im Bergpark Wilhelmshöhe. Statue und Oktogon müssen als Hauptmotiv klar hervortreten. Die Kaskaden bleiben gut erkennbar, aber optisch nachgeordnet. Bäume links/rechts sollen das Motiv ausgewogen rahmen. Die Aufnahme muss eine ausreichend große, ungestörte Wasserfläche für präzise Masken enthalten.

Die zuvor wiedergefundene Chat-Referenz ist generierte Konzeptkunst. Sie dient nur zur Beschreibung der gewünschten Komposition und ist kein reales Foto oder Produktionsasset.

## Geprüfte Kandidaten

### A. Dirk Schmidt — Herkules Wasserspiele, Mai 2006
- Quelle: https://commons.wikimedia.org/wiki/File:Herkules_wasserspiele_kaskaden_ws_ds_05_2006.JPG
- Original: 1.200 × 1.600 px, JPEG.
- Urheber: Dirk Schmidt.
- Sichtprüfung: echtes Hochformat mit Herkules, Oktogon, seitlichen Bäumen, mehreren Kaskadenstufen und tatsächlich fließendem Wasser; keine sichtbare Bauverkleidung in der geprüften Ansicht.
- Einschränkungen: relativ geringe Auflösung; viel heller Himmel im oberen Bereich; Herkules/Oktogon erscheinen im Verhältnis zur unteren Kaskade noch zu klein. Als Layout-/Masken-Prototyp interessant, aber nicht als finale Wallpaper-Grundlage empfohlen.
- Lizenz auf Commons: GFDL 1.2+ und mehrere CC BY-SA-Versionen (u. a. CC BY-SA 3.0). Bei Bearbeitung/Weitergabe müssen Urheber und Lizenz genannt werden; ShareAlike-Bedingungen beachten.
- Status: **Prüfkandidat, nicht integriert.**

### B. W. Bulach — Kaskaden, Oktogon und Herkules
- Quelle: https://commons.wikimedia.org/wiki/File:00_3172_Kaskaden,_Oktogon_und_Herkules_im_Bergpark_Kassel.jpg
- Original: 2.133 × 3.200 px, JPEG.
- Urheber: W. Bulach; Aufnahme vom 18. September 2010.
- Sichtprüfung: sehr gutes Hochformat und vollständige zentrale Achse; jedoch umfangreiche Restaurierungsgerüste/Verkleidungen am Oktogon und an der Pyramide, Kaskaden trocken.
- Lizenz: CC BY-SA 4.0.
- Status: **Für das Produktionsmotiv abgelehnt** (Bauzustand und fehlendes Wasser).

### C. Baummapper — Große Kaskaden, 14. Mai 2020
- Quelle: https://commons.wikimedia.org/wiki/File:Bergpark_Wilhelmsh%C3%B6he_-_Gro%C3%9Fe_Kaskaden_2020-05-14_a.JPG
- Original: 2.736 × 3.648 px, JPEG.
- Urheber: Baummapper.
- Sichtprüfung: gute Hochformatauflösung und zentrale Perspektive, aber deutlich sichtbare Restaurierungsgerüste und trockene Kaskaden.
- Lizenz: CC BY-SA 3.0 DE / CC BY-SA 3.0.
- Status: **Für das Produktionsmotiv abgelehnt** (Bauzustand und fehlendes Wasser).

### D. New York-air — Wasserspiele und Kaskaden am Herkules, 2022
- Quelle: https://commons.wikimedia.org/wiki/File:Wasserspiele_und_Kaskaden_am_Herkules.jpg
- Original: 2.578 × 3.926 px, JPEG.
- Urheber: New York-air.
- Sichtprüfung: gute Hochformatauflösung, aber Gerüst-/Verkleidungselement am Oktogon, trockene Kaskaden und ein sehr dominantes Neptunbassin im Vordergrund.
- Lizenz: CC BY-SA 4.0.
- Status: **Für das Produktionsmotiv abgelehnt** (Bauzustand und Komposition).

## Entscheidung
Noch kein Foto als Produktionsbasis übernehmen. Die Kandidaten mit guter Auflösung zeigen Restaurierungszustände oder trockene Kaskaden; der Kandidat mit sichtbarem Wasser ist für moderne Hochkant-Displays zu niedrig aufgelöst und hat nicht die gewünschte Motivgewichtung.

Nächster sinnvoller Weg:
1. Eine neuere, hochauflösende Aufnahme ohne Baugerüste und mit laufenden Kaskaden suchen oder eine eigene Aufnahme / ausdrückliche Nutzungserlaubnis beschaffen.
2. Lizenz vor Download und Einbindung prüfen; Urheber, Quellseite, Lizenzversion und Änderungen dauerhaft dokumentieren.
3. Erst danach einen nicht-destruktiven Hochkant-Crop testen, bei dem Herkules/Oktogon größer erscheinen, ohne die Kaskaden vollständig zu verlieren.
4. Präzise Wasser-Masken separat erstellen. Architektur, Statue, Felsen, Wege und Bäume bleiben in einer unveränderten Basisebene.

## Technische Asset-Pipeline
- Originalfoto unverändert und mit Quellen-/Lizenznachweis archivieren.
- Wallpaper-Basis als optimierte, hochauflösende Textur erzeugen; keine generative Ersetzung von Architektur oder Landschaft.
- Wasser-Masken als separate Graustufen-/Alpha-Ebenen erstellen: jede Kaskadenstufe, Wasserbecken und sichtbare Strömungsfläche getrennt markieren.
- Schutzmaske für feste Kanten, Steine, Mauern, Treppen, Geländer und Bäume verwenden.
- Bewegungsdaten nur innerhalb der Wasser-Masken anwenden; Textur-/Highlight-Verschiebung subtil und richtungsgebunden, keine flächigen blauen Streifen.
- Sprühnebel nur an realen Fallkanten und mit geringer Dichte.
- Tageszeit-/Wetter-Farbkorrektur als separate Render-Ebene halten; Basismotiv nicht für jede Tageszeit neu erzeugen.
- Android-Texturen passend zur Displayauflösung skalieren und GPU-/Speicherbedarf prüfen; keine großen Bitmaps pro Frame neu dekodieren.

## Lizenzhinweis
CC BY erlaubt Bearbeitung mit Namensnennung und Lizenzhinweis. CC BY-SA verlangt zusätzlich, dass bearbeitete Fassungen unter derselben oder einer kompatiblen Lizenz geteilt werden. Vor Veröffentlichung ist zu prüfen, wie die Lizenz des Bild-Derivats im Verhältnis zur App und zum APK-Paket erfüllt wird. Keine der hier recherchierten Dateien wurde in den App-Quellcode übernommen.
