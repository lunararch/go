Feature: Go Spel Setup & Configuratie
  Als speler wil ik een nieuw Go spel kunnen starten op een 19x19 bord

  Scenario: Succesvol starten van een nieuw Go spel
    Given ik ben op de Go spel applicatie
    When ik klik op "Nieuw Spel"
    Then zie ik een leeg 19x19 bord
    And zie ik 361 kruispunten op het bord
    And zie ik 9 hoshi punten gemarkeerd op posities:
      | positie |
      | D4      |
      | D10     |
      | D16     |
      | K4      |
      | K10     |
      | K16     |
      | Q4      |
      | Q10     |
      | Q16     |
    And zie ik de indicator "Zwart aan zet"
    And zie ik "Komi: 7.5 punten voor Wit"

  Scenario: Fout bij starten zonder netwerkverbinding
    Given ik ben op de Go spel applicatie
    And de netwerkverbinding is verbroken
    When ik klik op "Nieuw Spel"
    Then zie ik een foutmelding "Kan geen nieuw spel starten"
    And blijf ik op de huidige pagina


Feature: Basis Gameplay - Steen Plaatsen
  Als speler wil ik een steen kunnen plaatsen op een leeg kruispunt

  Scenario: Succesvol plaatsen van eerste zwarte steen
    Given er is een nieuw 19x19 Go spel gestart
    And het is de beurt van Zwart
    When ik klik op kruispunt "D4"
    Then zie ik een zwarte steen op kruispunt "D4"
    And zie ik visuele feedback (animatie) bij de plaatsing
    And zie ik de indicator "Wit aan zet"
    And blijft de steen op kruispunt "D4" staan

  Scenario: Kan geen steen plaatsen op bezet kruispunt
    Given er is een nieuw 19x19 Go spel gestart
    And er staat een zwarte steen op kruispunt "D4"
    And het is de beurt van Wit
    When ik klik op kruispunt "D4"
    Then zie ik een foutmelding "Dit kruispunt is al bezet"
    And blijft de zwarte steen op kruispunt "D4"
    And zie ik nog steeds de indicator "Wit aan zet"
    And wordt er geen witte steen geplaatst


Feature: Liberties Berekening
  Als systeem wil ik de liberties van elke steen/groep kunnen berekenen

  Scenario: Correct berekenen van liberties voor enkele steen in het midden
    Given er is een nieuw 19x19 Go spel gestart
    When ik plaats een zwarte steen op "K10"
    Then heeft de zwarte steen op "K10" 4 liberties
    And zijn de liberties op posities "J10, K9, K11, L10"

  Scenario: Correct berekenen van liberties voor steen in hoek
    Given er is een nieuw 19x19 Go spel gestart
    When ik plaats een zwarte steen op "A1"
    Then heeft de zwarte steen op "A1" 2 liberties
    And zijn de liberties op posities "A2, B1"

  Scenario: Liberties worden verkeerd berekend met diagonalen
    Given er is een nieuw 19x19 Go spel gestart
    And ik plaats een zwarte steen op "K10"
    When het systeem berekent liberties inclusief diagonalen
    Then wordt een fout gedetecteerd in de liberty berekening
    And moet het systeem alleen horizontale en verticale liberties tellen


Feature: Groepen Herkenning
  Als systeem wil ik stenen van dezelfde kleur die aangrenzend zijn als groep herkennen

  Scenario: Horizontaal aangrenzende stenen vormen groep
    Given er is een nieuw 19x19 Go spel gestart
    When ik plaats zwarte stenen op:
      | positie |
      | D4      |
      | E4      |
      | F4      |
    Then vormen de zwarte stenen op "D4, E4, F4" één groep
    And heeft deze groep 8 liberties

  Scenario: Diagonaal geplaatste stenen vormen geen groep
    Given er is een nieuw 19x19 Go spel gestart
    When ik plaats zwarte stenen op:
      | positie |
      | D4      |
      | E5      |
    Then vormen de zwarte stenen op "D4" en "E5" twee aparte groepen
    And heeft de steen op "D4" 4 liberties
    And heeft de steen op "E5" 4 liberties


Feature: Vangst Mechanisme
  Als systeem wil ik automatisch stenen zonder liberties verwijderen

  Scenario: Enkele witte steen wordt gevangen
    Given er is een nieuw 19x19 Go spel gestart
    And er staat een witte steen op "K10"
    And er staan zwarte stenen op "J10, K9, L10"
    When ik plaats een zwarte steen op "K11"
    Then wordt de witte steen op "K10" van het bord verwijderd
    And zie ik "Gevangen: 1 witte steen"
    And is kruispunt "K10" nu leeg

  Scenario: Groep van 3 zwarte stenen wordt gevangen
    Given er is een nieuw 19x19 Go spel gestart
    And er staan zwarte stenen op "D4, E4, F4"
    And de zwarte groep is omringd door witte stenen behalve één liberty
    When ik plaats een witte steen op de laatste liberty van de zwarte groep
    Then worden alle 3 zwarte stenen van het bord verwijderd
    And zie ik "Gevangen: 3 zwarte stenen"
    And zijn kruispunten "D4, E4, F4" nu leeg

  Scenario: Fout wanneer eigen groep zou worden gevangen (zelfmoord)
    Given er is een nieuw 19x19 Go spel gestart
    And er is een witte groep zonder liberties behalve één kruispunt
    And het is de beurt van Wit
    When ik probeer een witte steen te plaatsen die de groep zonder liberties laat
    Then zie ik een foutmelding "Illegale zet: zelfmoord is niet toegestaan"
    And wordt de witte steen niet geplaatst
    And blijft het de beurt van Wit


Feature: Illegale Zetten - Zelfmoord Regel
  Als systeem wil ik zelfmoord-zetten blokkeren

  Scenario: Zelfmoord-zet is toegestaan als het tegenstander stenen vangt
    Given er is een nieuw 19x19 Go spel gestart
    And er staat een witte groep op "D4, E4" met 1 liberty op "D5"
    And zwarte stenen omringen de witte groep
    And het is de beurt van Zwart
    When ik plaats een zwarte steen op "D5"
    Then wordt de zet geaccepteerd
    And worden de witte stenen op "D4, E4" gevangen
    And blijft de zwarte steen op "D5" staan

  Scenario: Pure zelfmoord-zet wordt geblokkeerd
    Given er is een nieuw 19x19 Go spel gestart
    And er staan witte stenen die kruispunt "D4" omringen
    And het is de beurt van Zwart
    When ik probeer een zwarte steen te plaatsen op "D4"
    Then zie ik een foutmelding "Illegale zet: deze steen zou direct zonder liberties zijn"
    And wordt de zwarte steen niet geplaatst
    And blijft het de beurt van Zwart
    And is kruispunt "D4" nog steeds leeg


Feature: Ko Regel
  Als systeem wil ik basis Ko-situaties detecteren

  Scenario: Ko-situatie wordt correct gedetecteerd en geblokkeerd
    Given er is een nieuw 19x19 Go spel gestart
    And er is een Ko-situatie op kruispunt "K10"
    And Zwart heeft zojuist een witte steen op "K10" gevangen
    And het is nu de beurt van Wit
    When Wit probeert direct de zwarte steen terug te vangen op "K10"
    Then zie ik een foutmelding "Illegale zet: Ko regel - directe terugvangst niet toegestaan"
    And wordt de witte steen niet geplaatst
    And blijft het de beurt van Wit

  Scenario: Ko mag wel na tussenliggende zet
    Given er is een nieuw 19x19 Go spel gestart
    And er was een Ko-situatie op kruispunt "K10"
    And Zwart heeft een witte steen op "K10" gevangen
    And Wit heeft een tussenliggende zet gespeeld op "A1"
    And Zwart heeft gereageerd op "A2"
    And het is nu de beurt van Wit
    When Wit plaatst een steen op de Ko-positie "K10"
    Then wordt de zet geaccepteerd
    And wordt de zwarte steen gevangen


Feature: Einde Spel - Twee Passen
  Als systeem wil ik detecteren wanneer beide spelers achter elkaar passen

  Scenario: Spel eindigt na twee opeenvolgende passen
    Given er is een Go spel gaande
    And het is de beurt van Zwart
    When Zwart kiest "Pas"
    And Wit kiest "Pas"
    Then zie ik de melding "Spel beëindigd - beide spelers hebben gepast"
    And zie ik de optie "Ga naar Score Fase"
    And zie ik de optie "Hervat Spel"

  Scenario: Spel gaat door na slechts één pas
    Given er is een Go spel gaande
    And het is de beurt van Zwart
    When Zwart kiest "Pas"
    And Wit plaatst een steen op "K10"
    Then blijft het spel doorgaan
    And is het de beurt van Zwart
    And zie ik geen einde-spel melding


Feature: Einde Spel - Dode Stenen Markeren
  Als speler wil ik dode stenen kunnen markeren aan het eind

  Scenario: Beide spelers akkoord met dode stenen markering
    Given het spel is beëindigd na twee passen
    And we zijn in de score fase
    When Zwart markeert witte stenen op "D4, E4" als dood
    And Wit accepteert deze markering
    Then worden de stenen op "D4, E4" visueel gemarkeerd als dood
    And worden deze stenen meegeteld als gevangenen voor Zwart
    And zie ik de bijgewerkte score

  Scenario: Onenigheid over dode stenen - terugkeer naar spel
    Given het spel is beëindigd na twee passen
    And we zijn in de score fase
    When Zwart markeert witte stenen op "D4, E4" als dood
    And Wit wijst deze markering af
    Then zie ik de opties:
      | optie                    |
      | Hervat Spel              |
      | Onderhandel Verder       |
    And blijven de stenen op "D4, E4" op het bord
    When Wit kiest "Hervat Spel"
    Then keren we terug naar de speel fase
    And is het de beurt van Zwart


Feature: Scoring - Chinese Regels
  Als systeem wil ik score kunnen berekenen volgens Chinese regels

  Scenario: Correcte score berekening met Chinese regels
    Given het spel is beëindigd
    And alle dode stenen zijn gemarkeerd en geaccepteerd
    When het systeem berekent de scores
    Then zie ik de volgende score breakdown:
      | speler | stenen | territorium | totaal |
      | Zwart  | 45     | 32          | 77     |
      | Wit    | 40     | 36          | 76.5   |
    And zie ik "Komi voor Wit: 7.5 punten (al toegepast)"
    And zie ik "Winnaar: Zwart met 0.5 punt verschil"

  Scenario: Score berekening faalt bij niet-geaccepteerde dode stenen
    Given het spel is beëindigd
    And er zijn dode stenen gemarkeerd door één speler
    And de andere speler heeft deze nog niet geaccepteerd
    When het systeem probeert de score te berekenen
    Then zie ik een waarschuwing "Score kan niet berekend worden"
    And zie ik "Beide spelers moeten akkoord gaan met dode stenen"
    And wordt geen definitieve score getoond