# Volledige Spelregels van Go

## 1. Inleiding

Go (ook bekend als Wei-Chi, Baduk, of Weiqi) is een strategisch bordspel voor twee spelers dat meer dan 2500 jaar oud
is.
Ondanks de eenvoudige regels biedt Go een ongekende strategische diepte.

## 2. Spelmateriaal

### 2.1 Het Bord

- **Standaard formaat**: 19×19 lijnen (361 kruispunten)
- **Alternatieve formaten**:
    - 13×13 (voor beginners en snellere spellen)
    - 9×9 (voor complete beginners)
- Het bord heeft **referentiepunten** (hoshi/sterren) gemarkeerd op bepaalde kruispunten

### 2.2 Stenen

- **Zwart**: 181 stenen
- **Wit**: 180 stenen
- Vorm: lens-vormige schijven
- Stenen worden geplaatst op de **kruispunten** van de lijnen, niet in de vakjes

## 3. Basisregels

### 3.1 Beginpositie

- Het bord is aan het begin **leeg** (tenzij er handicap-stenen worden gebruikt)
- Zwart speelt altijd eerst
- Spelers plaatsen afwisselend één steen per beurt

### 3.2 Het Plaatsen van Stenen

- Een zet bestaat uit het plaatsen van één steen op een **leeg kruispunt**
- Stenen worden geplaatst op kruispunten, inclusief de randen en hoeken
- **Eenmaal geplaatst, worden stenen niet meer verplaatst** (tenzij ze gevangen worden)
- Stenen mogen **niet gestapeld** worden

### 3.3 Passen

- Een speler mag **passen** in plaats van een steen te plaatsen
- Passen is altijd legaal
- Bij passen kan de speler een "passteen" aan de tegenstander geven (optioneel, afhankelijk van regelsysteem)

## 4. Liberties (Vrijheden)

### 4.1 Definitie

- Een **liberty** is een leeg kruispunt dat direct grenst aan een steen of groep langs de lijnen
- Liberties tellen **horizontaal en verticaal**, NIET diagonaal
- Een steen op een kruispunt in het midden heeft maximaal 4 liberties
- Een steen aan de rand heeft maximaal 3 liberties
- Een steen in de hoek heeft maximaal 2 liberties

### 4.2 Groepen

- Stenen van dezelfde kleur op **aangrenzende kruispunten** (horizontaal of verticaal) vormen een **groep**
- Een groep deelt haar liberties: de liberties van de groep zijn alle lege kruispunten direct grenzend aan de groep

## 5. Het Vangen van Stenen

### 5.1 Basisregel

- Een steen of groep wordt **gevangen** wanneer alle liberties bezet zijn door vijandelijke stenen
- Gevangen stenen worden **onmiddellijk van het bord verwijderd** en worden **gevangenen** van de tegenstander

### 5.2 Volgorde van Vangen

- Wanneer een zet wordt gespeeld die zowel eigen als vijandelijke stenen zonder liberties laat:
    1. Eerst worden vijandelijke stenen gevangen en verwijderd
    2. Daarna wordt gecontroleerd of de geplaatste steen/groep liberties heeft
    3. Als de eigen steen/groep daarna liberties heeft, is de zet legaal

## 6. Illegale Zetten

### 6.1 Zelfmoord (Suicide Rule)

- Het is **illegaal** om een steen te plaatsen waar deze onmiddellijk zonder liberties zou zijn, **tenzij** die zet
  vijandelijke stenen vangt
- Een zet die vijandelijke stenen vangt en daardoor zelf liberties krijgt, is legaal

### 6.2 Ko-Regel (Herhalingsregel)

#### Basis Ko

- Het is **verboden** om een zet te spelen die de bordsituatie precies herstelt zoals deze was na je vorige zet
- Dit voorkomt oneindige herhalingen van "vangen-terugvangen"

#### Superko (Positional Superko)

- Sommige regelsystemen hanteren een strengere regel: het is illegaal om **enige** eerdere bordsituatie uit het spel te
  herhalen
- Dit voorkomt ook complexere herhalingen
- De **AGA-regels** en veel westerse regels gebruiken superko
- Japanse en Koreaanse regels gebruiken vaak alleen de basis ko-regel

## 7. Leven en Dood

### 7.1 Ogen

- Een **oog** is een leeg kruispunt dat volledig omringd is door stenen van één kleur
- Een oog kan niet gevangen worden (een steen erin plaatsen zou zelfmoord zijn)

### 7.2 Twee Ogen = Leven

- Een groep met **twee of meer ogen** is **onneembaar** (levend)
- Reden: om de groep te vangen moet je beide ogen vullen, maar elke poging om één oog te vullen resulteert in
  onmiddellijke gevangname van die steen

### 7.3 Dode Stenen

- Stenen die niet twee ogen kunnen maken en niet kunnen ontsnappen zijn **dood**
- Dode stenen kunnen aan het eind van het spel verwijderd worden zonder daadwerkelijk gevangen te worden

## 8. Einde van het Spel

### 8.1 Wanneer Eindigt het Spel

- Het spel eindigt wanneer **beide spelers achtereenvolgens passen**
- Na twee opeenvolgende passen moeten spelers het eens worden over de status van alle groepen

### 8.2 Status Bepalen

- Spelers proberen **consensus** te bereiken over welke stenen dood zijn
- Dode stenen worden verwijderd en tellen als gevangenen
- Bij **onenigheid**: het spel wordt hervat om de status definitief te bepalen
    - Spel gaat door totdat consensus is bereikt
    - Of totdat beide spelers twee keer achter elkaar passen

## 9. Scoring (Puntentelling)

Er zijn twee hoofdsystemen: **Chinese (Area)** en **Japanse (Territory)**

### 9.1 Chinese Scoring (Area Scoring)

#### Berekening

1. Tel alle **kruispunten** die je controleert:
    - Lege kruispunten volledig omringd door jouw stenen (territorium)
    - Kruispunten bezet door jouw eigen stenen
2. Tel dit bij elkaar op = je **area**
3. Gevangenen worden NIET geteld
4. Speler met het hoogste totaal wint

### 9.2 Japanse Scoring (Territory Scoring)

#### Berekening

1. Tel je **territorium**: lege kruispunten volledig omringd door jouw stenen
2. Tel je **gevangenen**: stenen die je hebt gevangen (inclusief dode stenen aan het eind)
3. Totaal = Territorium + Gevangenen
4. Speler met het hoogste totaal wint

## 10. Komi (Compensatie)

### 10.1 Doel

- **Komi** compenseert Wit voor het nadeel van als tweede te beginnen
- Standaard komi varieert tussen **5,5 en 7,5 punten**
- De halve punt voorkomt gelijkspel

## 11. Handicap

### 11.1 Doel

- Zwakkere spelers krijgen **handicap-stenen** om het spel eerlijker te maken
- Maximum: **9 stenen** op een 19×19 bord

## 12. Speciale Situaties

### 12.1 Triple Ko

- Een situatie met drie Ko's die een cyclus kunnen vormen
- Onder **Chinese en Japanse regels**: wordt beschouwd als **gelijkspel** als geen speler opgeeft

## 13. Etiquette en Praktijk

### 13.1 Tijdens het Spel

- Stenen worden niet meer verplaatst na plaatsing
- Spreek af welk regelsysteem je gebruikt voordat je begint

## 16. Tips voor Implementatie

1. **Bordrepresentatie**: 19×19 grid van kruispunten
2. **Zet validatie**: Check illegale zetten (zelfmoord, ko)
3. **Liberties berekening**: Breadth-first search voor groepen
4. **Vangst detectie**: Verwijder groepen zonder liberties
5. **Ko detectie**: Hash van bordposities bijhouden
6. **Eindspel**: Twee opeenvolgende passen detecteren
7. **Scoring**: Chinese of Japanse methode implementeren
8. **Status bepaling**: UI voor spelers om dode stenen te markeren
