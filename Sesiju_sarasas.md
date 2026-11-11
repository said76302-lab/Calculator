# MIPT Praktikos darbas #3: Skaičiuotuvas

**Studentas / GitHub:** [said76302-lab/Calculator](https://github.com/said76302-lab/Calculator.git)  
**Atlikimo data:** 2026-11-11  

---

## Naudotų AI sesijų suvestinė

Šiame faile pateikiamas atliktų AI sesijų sąrašas pagal užduoties 6 ir 7 reikalavimus. Kiekviename etape buvo naudojama atskira AI sesija.

---

### Sesija #1: Architektūros derinimas (/grill-me) ir kodo generavimas

- **AI įrankis:** Google Antigravity
- **Naudotas modelis:** Gemini 3.8 Flash
- **Data:** 2026-11-11

#### Vartotojo pateiktos užklausos (Prompts):
1. `Connect to android studio`
2. `There is what you need to do with my project` *(pateiktas praktikos darbo #3 reikalavimų PDF failas)*
3. **Interaktyvūs atsakymai į `/grill-me` reikalavimų klausimus:**
   - Kalba: Java
   - Skaičiavimo modelis: Windows Standartinis (nuoseklus operacijų vykdymas, pvz., `2 + 3 × 4 = 20`)
   - Istorijos rodymas: Iškylantis/persidengiantis skydelis su sąrašu ir šiukšliadėžės piktograma
   - Lokalizacija: Anglų kalba (numatytoji `values/strings.xml`) ir lietuvių kalba (`values-lt/strings.xml`)

#### Pasiekti rezultatai:
- Sukurtas nepriklausomas skaičiavimo variklis **from scratch** be jokių trečiųjų šalių bibliotekų: [`CalculatorEngine.java`](app/src/main/java/com/example/skaiiuokl/CalculatorEngine.java).
- Realizuotos visos reikalaujamos operacijos: sudėtis (`+`), atimtis (`−`), daugyba (`×`), dalyba (`÷`), kvadratinė šaknis (`²√x`), kėlimas kvadratu (`x²`), procentai (`%`), trupmena (`1/x`).
- Realizuotos papildomos operacijos: ženklų trynimas (`⌫`), visiško išvalymo (`C`), įvesties išvalymo (`CE`), ženklo keitimo (`+/-`).
- Realizuotas skaičiavimų istorijos kaupimas ir atvaizdavimas su [`HistoryAdapter.java`](app/src/main/java/com/example/skaiiuokl/HistoryAdapter.java) ir [`HistoryItem.java`](app/src/main/java/com/example/skaiiuokl/HistoryItem.java).
- Sukurtas vartotojo sąsajos maketas [`activity_main.xml`](app/src/main/res/layout/activity_main.xml), preciziškai atkartojantis Windows 10/11 Standard Calculator išvaizdą.
- Paruošti vektoriniai resursai (`ic_menu`, `ic_history`, `ic_delete`, `ic_backspace`) ir mygtukų stiliai.
- Sukurti ir sėkmingai įvykdyti automatiniai vienetų testai [`CalculatorEngineTest.java`](app/src/test/java/com/example/skaiiuokl/CalculatorEngineTest.java).
- Gradle build (`assembleDebug` ir `testDebugUnitTest`) sėkmingas (`BUILD SUCCESSFUL`).

---

### Sesija #2: Kodo peržiūra („Code Review“) ir 2 prioritetiniai pakeitimai

- **AI įrankis:** Google Antigravity
- **Naudotas modelis:** Gemini 3.8 Flash
- **Data:** 2026-11-11

#### Vartotojo pateiktos užklausos:
1. `Ar matai praeitą mūsų sesiją ?`
2. `Taip tęsiam antrą sesiją`

#### Pasiekti rezultatai:
- **Atlikta kodo peržiūra („Code Review“)**: analizuota sistemos architektūra, Android gyvavimo ciklo ypatumai, kraštutiniai atvejai (dalyba iš nulio, tikslumas) bei atitiktis užduoties vizualiam pavyzdžiui.
- **Realizuoti 2 aukščiausio prioriteto patobulinimai**:
  1. **Būsenos išsaugojimas keičiant ekrano padėtį (Screen Rotation / Configuration Change)**:
     - Sukurti `saveState()` ir `restoreState()` metodai [`CalculatorEngine.java`](app/src/main/java/com/example/skaiiuokl/CalculatorEngine.java) su `Serializable` būsenos objektu.
     - `MainActivity.java` integruotas `onSaveInstanceState` ir būsenos atstatymas per `savedInstanceState` (išsaugoma įvestis, akumuliatorius, operatorius, istorijos įrašai bei istorijos skydelio matomumas).
  2. **Atminties funkcijų (MC, MR, M+, M-, MS) pilna realizacija**:
     - `CalculatorEngine` papildytas metodais `memoryStore()`, `memoryRecall()`, `memoryAdd()`, `memorySubtract()`, `memoryClear()` ir `hasMemory()`.
     - `MainActivity` susieti visi atminties juostos mygtukai, realizuotas dinaminis `MC` ir `MR` mygtukų įgalinimas / permatomumo valdymas (kai atmintyje nieko nėra, mygtukai pasyvūs).
- **Testavimas**:
  - `CalculatorEngineTest.java` papildyta naujais vienetų testais `testMemoryOperations` ir `testStateSaveAndRestore`.
  - Gradle `testDebugUnitTest` ir `assembleDebug` įvykdyti be klaidų (`BUILD SUCCESSFUL`).

---

### Sesija #3: Vartotojo dokumentacija (README.md)

- **AI įrankis:** Google Antigravity
- **Naudotas modelis:** Gemini 3.8 Flash
- **Data:** 2026-11-11

#### Vartotojo pateiktos užklausos:
1. `Pratęsk 3 sesiją šitame pokalbyje matysi praeitus pokalbius ir duodu leidimą prie visų failų ir editinimų`
2. `I am giving you permission to all the access`

#### Pasiekti rezultatai:
- Sukurta išsami ir profesionali vartotojo dokumentacija [`README.md`](README.md), paruošta GitHub repozitorijos aprašymui:
  - **Projekto apžvalga ir statuso ženkliukai**: pateikti Android, Java 11, Gradle, SDK versijų ženkliukai bei bendra projekto paskirtis.
  - **Skaičiavimo modelis**: detaliai paaiškinta Windows Standartinės skaičiuoklės nuoseklaus vykdymo logika (pvz. $2 + 3 \times 4 = 20$) ir pakartotinio lygybės (`=`) mygtuko veikimas.
  - **Matematinės operacijos**: aprašytos binarinės (`+`, `−`, `×`, `÷`) ir unarinės (`²√x`, `x²`, `1/x`, `%`, `+/−`, `⌫`, `CE`, `C`) operacijos.
  - **Atminties valdymas**: dokumentuoti `MS`, `MR`, `M+`, `M−`, `MC` veiksmai bei dinaminis mygtukų įgalinimo / permatomumo elgesys.
  - **Istorijos skydelis**: aprašytas iškylančio skydelio veikimas, ankstesnių rezultatų įkėlimas į ekraną paspaudus ant įrašo, istorijos išvalymas ir sistemos mygtuko „Atgal“ apdorojimas.
  - **Būsenos išsaugojimas (Lifecycle)**: aprašytas ekrano pasukimo (portrait/landscape) ir veiklos perkūrimo atsparumas per `onSaveInstanceState` ir `CalculatorEngine.State`.
  - **Tikslumas ir saugumas**: paaiškintas `BigDecimal` ir `MathContext(16, RoundingMode.HALF_UP)` naudojimas, saugus dalybos iš nulio apdorojimas be programos lūžimo.
  - **Daugiakalbiškumas**: aprašyta anglų (`res/values/strings.xml`) ir lietuvių (`res/values-lt/strings.xml`) lokalizacija.
  - **Architektūra ir testavimas**: pateikta failų struktūra, automatizuotų JUnit testų apžvalga bei diegimo / paleidimo instrukcijos (`./gradlew testDebugUnitTest`, `./gradlew assembleDebug`).
- Patikrinta projekto būklė: visi automatizuoti vienetų testai sėkmingai išlaikyti (`BUILD SUCCESSFUL`).

---

### Sesija #4: GitHub commit ir push veiksmai į origin master

- **AI įrankis:** Google Antigravity
- **Naudotas modelis:** Gemini 3.8 Flash
- **Data:** 2026-11-11

#### Vartotojo pateiktos užklausos:
1. `Pagal dėstytojo reikalavimus, paskutiniam etapui (Sesija #4: GitHub commit ir push veiksmai į origin master) atidarykite naują pokalbį (+ New Chat).`
2. `Pradėk 4 sesiją čia`

#### Pasiekti rezultatai:
- **Projekto parengties patikrinimas**: patikrinti visi pakeitimai (`git status`), įsitikinta, kad visi skaičiuotuvo komponentai, resursai, testai ir dokumentacija paruošti galutiniam pateikimui.
- **Failų indeksavimas (`git add .`)**: į Git indeksą įtraukti visi sukurti ir atnaujinti failai:
  - `README.md` (pilna projekto dokumentacija)
  - `Sesiju_sarasas.md` (išsami AI sesijų ataskaita)
  - Naujos Java klasės (`CalculatorEngine.java`, `HistoryAdapter.java`, `HistoryItem.java`)
  - Vartotojo sąsajos maketai ir resursai (`activity_main.xml`, `item_history.xml`, vektorinės piktogramos ir stiliai)
  - Vienetų testai (`CalculatorEngineTest.java`)
  - Lokalizacijos resursai (`values/strings.xml`, `values-lt/strings.xml`, `colors.xml`)
- **Kodo fiksavimas (`git commit`)**: atliktas struktūruotas commit su aiškiu pranešimu: `Complete Calculator implementation: engine, UI, history, state preservation, tests, and documentation (Sessions 1-4)`.
- **Nuotolinis sinchronizavimas (`git push origin master`)**: visi pakeitimai sėkmingai nusiųsti į GitHub repozitoriją [said76302-lab/Calculator](https://github.com/said76302-lab/Calculator.git).
- **Projekto užbaigimas**: visos 4 praktinio darbo sesijos pilnai ir sėkmingai įgyvendintos pagal dėstytojo reikalavimus.
