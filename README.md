# Лаборатори №12: Загварт суурилсан тест ба мини model checker

**Оюутны нэр:** О.Дэлгэрмаа
**Оюутны код:** B232270024

## Орчин

```text
$ java -version
openjdk version "17.0.19" 2026-04-21
OpenJDK Runtime Environment (build 17.0.19+10-1-deb12u2-Debian)
OpenJDK 64-Bit Server VM (build 17.0.19+10-1-deb12u2-Debian, mixed mode, sharing)

$ mvn -version
Apache Maven 3.9.9
Maven home: /usr/share/maven
Java version: 17.0.19, vendor: Debian, runtime: /usr/lib/jvm/java-17-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "6.12.118+deb13-amd64", arch: "amd64", family: "unix"
```

## Хэсэг A: FSM (Mermaid)

`GumballMachine.java` файлын толгойн спецификациас гаргасан төлөвийн диаграм.
Шошго нь `event [guard] / activity (буцаах утга)` хэлбэртэй. Нийт **13 шилжилт**
(IDLE 4, READY 5, SOLD_OUT 4) + **эхлэлийн 2** шилжилт.

Диаграм цэгцтэй харагдахын тулд нэг хос төлөвийн хоорондох шилжилтүүдийг (жишээ нь
өөр рүүгээ буцах үл тоомсорлогдох шилжилтүүд) **нэг сум дээр мөр мөрөөр** бичсэн.
Мөр бүр `T1`…`T13` дугаартай тусдаа шилжилт бөгөөд Хэсэг B-гийн хүснэгттэй дугаараараа таарна.

```mermaid
stateDiagram-v2
    direction LR

    [*] --> IDLE : S1 new(n) [n > 0]
    [*] --> SOLD_OUT : S2 new(n) [n == 0]

    IDLE --> READY : T1 insertCoin / hasCoin=true (true)
    READY --> IDLE : T6 ejectCoin / зоос буцаана (true)<br/>T7 turnCrank [gumballs > 1] / бохь гаргана (true)
    READY --> SOLD_OUT : T8 turnCrank [gumballs == 1] / бохь гаргана (true)
    SOLD_OUT --> IDLE : T13 refill(n) [n > 0] / gumballs += n (true)

    IDLE --> IDLE : T2 ejectCoin / үл тоомсорлоно (false)<br/>T3 turnCrank / үл тоомсорлоно (false)<br/>T4 refill(n) [n > 0] / gumballs += n (true)
    READY --> READY : T5 insertCoin / илүү зоос буцаана (false)<br/>T9 refill(n) [n > 0] / gumballs += n (true)
    SOLD_OUT --> SOLD_OUT : T10 insertCoin / зоос шууд буцаана (false)<br/>T11 ejectCoin / үл тоомсорлоно (false)<br/>T12 turnCrank / үл тоомсорлоно (false)
```

Тэмдэглэл: `refill(n)` нь `n <= 0` үед ямар ч төлөвт өөрчлөлтгүй үлдэж `false`
буцаана (хүснэгтэд T14 гэж нэг мөрөөр тэмдэглэсэн).

## Хэсэг B: Шилжилтийн 100% хамралттай тестүүд

Тест файл: [`src/test/java/mn/edu/must/sqat/GumballMachineTest.java`](src/test/java/mn/edu/must/sqat/GumballMachineTest.java).
Шилжилт бүрд тусдаа нэг тест; тест бүр төлөвт хүргэх богино бэлтгэл → event → assert
(очих төлөв, буцаах утга, `gumballs`, `dispensed`).

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|----------|-------|-------|------------|-------------|
| S1 | [*] | new GumballMachine(n) | n > 0 | IDLE | `s1_init_positive_goesToIdle` |
| S2 | [*] | new GumballMachine(n) | n == 0 | SOLD_OUT | `s2_init_zero_goesToSoldOut` |
| T1 | IDLE | insertCoin | — | READY | `t1_idle_insertCoin_goesToReady` |
| T2 | IDLE | ejectCoin | — | IDLE (false) | `t2_idle_ejectCoin_ignored` |
| T3 | IDLE | turnCrank | — | IDLE (false) | `t3_idle_turnCrank_ignored` |
| T4 | IDLE | refill(n) | n > 0 | IDLE | `t4_idle_refill_staysIdle` |
| T5 | READY | insertCoin | — | READY (false) | `t5_ready_insertCoin_ignored` |
| T6 | READY | ejectCoin | — | IDLE | `t6_ready_ejectCoin_goesToIdle` |
| T7 | READY | turnCrank | gumballs > 1 | IDLE | `t7_ready_turnCrank_manyLeft_goesToIdle` |
| T8 | READY | turnCrank | gumballs == 1 | SOLD_OUT | `t8_ready_turnCrank_lastOne_goesToSoldOut` |
| T9 | READY | refill(n) | n > 0 | READY | `t9_ready_refill_staysReady` |
| T10 | SOLD_OUT | insertCoin | — | SOLD_OUT (false) | `t10_soldOut_insertCoin_rejected` |
| T11 | SOLD_OUT | ejectCoin | — | SOLD_OUT (false) | `t11_soldOut_ejectCoin_ignored` |
| T12 | SOLD_OUT | turnCrank | — | SOLD_OUT (false) | `t12_soldOut_turnCrank_ignored` |
| T13 | SOLD_OUT | refill(n) | n > 0 | IDLE | `t13_soldOut_refill_goesToIdle` |
| T14 | дурын | refill(n) | n <= 0 | өөрчлөлтгүй (false) | `t14_anyState_refillNonPositive_ignored` |

Ажиллуулсан команд: `mvn -B clean test 2>&1 | tee results/mvn-test-B.txt`
(`-B` нь гаралтад ANSI өнгөний код орохгүй байлгах batch горим).

Үр дүн ([results/mvn-test-B.txt](results/mvn-test-B.txt)): **Tests run: 16, Failures: 0, Errors: 0, Skipped: 0 — BUILD SUCCESS (бүгд ногоон)**

**Энэ юуг баталж байна, юуг баталж чадахгүй вэ?** Бүх тест ногоон гарсан нь загварын 13
шилжилт (+ эхлэлийн 2) тус бүрийг дор хаяж нэг удаа ажиллуулж, очих төлөв, буцаах утга,
бохины тоо зөв гэдгийг баталж байна (100% шилжилтийн хамралт). Харин тест бүр нэг л
шилжилтийг, ганц тодорхой бэлтгэлээс, зөвхөн сонгосон assert-уудаар шалгадаг тул
assert хийгээгүй талбар (жишээ нь `hasCoin`) буруу утгатай үлдэх, эсвэл олон шилжилтийн
дараалал дээр инвариант зөрчигдөх тохиолдлыг баталж чадахгүй — шилжилтийн хамралт ≠ бүх
төлөв/дарааллын зөв байдал.

## Хэсэг C: Мини bounded model checker

Checker: [`src/test/java/mn/edu/must/sqat/ExplorerTest.java`](src/test/java/mn/edu/must/sqat/ExplorerTest.java) — JUnit тест.
Event-үүд: `insertCoin, ejectCoin, turnCrank, refill(2)`; эхний бохь `0, 1, 3`; гүн 0..5.
Гүнийг 0, 1, 2, … гэж өсгөж хайдаг (iterative deepening) тул анхны олдсон зөрчил нь хамгийн
богино сөрөг жишээ. Зөрчил олдсон ч хайлт зогсохгүй, эцэст нь `assertEquals(0, violations)`.

Ажиллуулсан команд: `mvn -B test -Dtest=ExplorerTest 2>&1 | tee results/checker-bug.txt`

Гаралт ([results/checker-bug.txt](results/checker-bug.txt)):

```text
=== Bounded model checker (гүн 0..5) ===
Шалгасан нийт дараалал (хоосныг оруулаад): 4095
Шалгасан хоосон бус дараалал: 4092
Зөрчилтэй дараалал: 196
Хамгийн богино сөрөг жишээ: эхний бохь=1, дараалал=[insertCoin, turnCrank] -> зөрчсөн: I3 (hasCoin <=> READY) [state=SOLD_OUT, hasCoin=true, gumballs=0]
[ERROR] Tests run: 1, Failures: 1, Errors: 0, Skipped: 0, Time elapsed: 0.065 s <<< FAILURE! -- in mn.edu.must.sqat.ExplorerTest
[ERROR] Tests run: 1, Failures: 1, Errors: 0, Skipped: 0
[INFO] BUILD FAILURE
```

**Хамгийн богино сөрөг жишээ (2 алхам):** эхний бохь = 1, дараалал `[insertCoin, turnCrank]`.
Үр дүнд машин `SOLD_OUT` төлөвт `hasCoin == true` үлдэж **I3 (hasCoin ⇔ READY)** зөрчигдөнө.

**Хэсэг B яагаад алдсан бэ?** Яг энэ дарааллыг `t8_ready_turnCrank_lastOne_goesToSoldOut`
тест ажиллуулдаг — өөрөөр хэлбэл шилжилт T8 *хамрагдсан*. Гэвч тэр тест зөвхөн очих
төлөв (`SOLD_OUT`), буцаах утга, `gumballs`, `dispensed`-ийг шалгаж, `hasCoin`-ийг assert
хийгээгүй тул алдаа ногоон тестийн дотор нуугдсан. Checker харин тест бичигчийн «юуг шалгах
вэ» сонголтоос хамаарахгүйгээр I1–I3-ыг төлөв бүр дээр бүхэлд нь шалгадаг тул шууд барьсан.

## Хэсэг D: Алдааг засах ба дахин баталгаажуулах

### Алдааны шинжилгээ

Сөрөг жишээнээс харахад `turnCrank()` сүүлийн бохийг гаргаад `SOLD_OUT` руу шилжихдээ
`hasCoin` талбарыг цэвэрлэхээ **мартсан**: `gumballs > 0` салаанд `hasCoin = false` байгаа ч
`else` (SOLD_OUT) салаанд байхгүй. Өөрөөр хэлбэл `hasCoin` талбар `SOLD_OUT` төлөвт «мартагдсан».

### D1: Регресс тест (засварын өмнө — УЛААН)

Сөрөг жишээг энгийн JUnit тест болгож `GumballMachineTest`-д нэмсэн:

```java
@Test
void regression_lastGumball_soldOut_mustClearCoin() {
    GumballMachine m = new GumballMachine(1);
    m.insertCoin();
    m.turnCrank();
    assertEquals(State.SOLD_OUT, m.getState());
    assertFalse(m.hasCoin(), "I3: SOLD_OUT төлөвт hasCoin false байх ёстой");
}
```

Команд: `mvn -B test -Dtest=GumballMachineTest 2>&1 | tee results/mvn-test-regression-red.txt`

```text
[ERROR]   GumballMachineTest.regression_lastGumball_soldOut_mustClearCoin:184 I3: SOLD_OUT төлөвт hasCoin false байх ёстой ==> expected: <false> but was: <true>
[ERROR] Tests run: 17, Failures: 1, Errors: 0, Skipped: 0
[INFO] BUILD FAILURE
```

### D2: Засвар (src/main зөвхөн энэ commit-д өөрчлөгдсөн)

```diff
@@ -60,8 +60,8 @@ public class GumballMachine {
         if (state != State.READY) return false;
         gumballs--;
         dispensed++;
+        hasCoin = false;   // зоос аль ч салаанд зарцуулагдана (SOLD_OUT-д мартагдаж байсан)
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
```

Регресс тест **улаан → ногоон**: засварын өмнө `Tests run: 17, Failures: 1`
([results/mvn-test-regression-red.txt](results/mvn-test-regression-red.txt)), засварын дараа
`GumballMachineTest` дээр `Tests run: 17, Failures: 0` ([results/mvn-test-final.txt](results/mvn-test-final.txt)).

Checker дахин ажиллуулсан: `mvn -B test -Dtest=ExplorerTest 2>&1 | tee results/checker-clean.txt`

```text
Шалгасан нийт дараалал (хоосныг оруулаад): 4095
Шалгасан хоосон бус дараалал: 4092
Зөрчилтэй дараалал: 0
Хамгийн богино сөрөг жишээ: байхгүй
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Бүх тест: `mvn -B clean test 2>&1 | tee results/mvn-test-final.txt`

```text
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.083 s -- in mn.edu.must.sqat.ExplorerTest
[INFO] Tests run: 17, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.039 s -- in mn.edu.must.sqat.GumballMachineTest
[INFO] Tests run: 18, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

**«Гүн 5-д зөрчилгүй» = «алдаагүй» гэсэн баталгаа мөн үү?** Үгүй. Энэ нь зөвхөн сонгосон
3 эхлэл (0, 1, 3 бохь), 4 event (`refill`-ийг зөвхөн `n = 2` утгаар) болон 5 хүртэлх урттай
дарааллын хүрээнд инвариант зөрчигдөхгүйг баталж байна; 6+ алхамтай, өөр эхний утгатай,
эсвэл өөр `refill(n)` аргументтай дараалал дээрх алдааг энэ хайлт харахгүй. Мөн зөвхөн
I1–I3 инвариантыг шалгадаг тул инвариантаар илэрхийлээгүй алдааг (жишээ нь `dispensed`
буруу тоолох) барихгүй — энэ нь хязгаарлагдмал (bounded) баталгаа, бүрэн нотолгоо биш.

## Дүгнэлт

**Загвараас тест гаргах:** Mermaid FSM-ээс шилжилт бүрд нэг тест гаргаснаар 13 шилжилт (+ эхлэлийн 2)
бүгд дор хаяж нэг удаа ажилласан гэдгийг системтэйгээр хангаж, спецификацийг ойлгомжтой баримтжуулсан
(хүснэгт ↔ тестийн нэр). Гэвч эдгээр 16 тест бүгд ногоон байхад машин алдаатай байсан: T8 шилжилт хамрагдсан ч
`hasCoin`-ийг assert хийгээгүй тул алдаа нуугдсан — шилжилтийн хамралт нь зөвхөн тест бичигчийн сонгосон
assert-уудын хэмжээнд л баталгаа өгдөг. **Инвариант шалгах:** bounded checker нь «ямар ч үед үнэн байх ёстой»
I1–I3 нөхцөлийг 4095 дарааллын эцсийн төлөв бүр дээр автоматаар шалгаж, хамгийн богино (2 алхамтай)
сөрөг жишээг шууд гаргаж өгсөн; энэ сөрөг жишээ нь регресс тест болж алдаа дахин гарахаас хамгаална.
Тиймээс хоёр арга бие биеэ нөхдөг: загвараас гаргасан тест зан төлөвийн тодорхой хүлээлтийг
(буцаах утга, үлдэгдэл) шалгадаг бол инвариант шалгалт бүх богино замыг хамарч, тест бичигчийн
анзаараагүй төлөв/талбарын хослолыг илрүүлдэг. **TLA+:** энэ лабын Хэсэг C-г «том» болгодог — бидний
30 мөр гараар бичсэн хайлтын оронд TLA+/TLC нь төлөвийн орон зайг автоматаар бүхэлд нь (давхардсан
төлөвийг нэгтгэж) хайдаг тул гүний хязгаар, тогтмол `refill(2)` гэх мэт хязгаарлалтгүйгээр, олон
эхлэлийн утга, параллел/олон процессын шилжилтийг ч хамарч, инвариант болон temporal (жишээ нь
«эцэст нь бохь гарна») шинжүүдийг шалгаж, зөрчил олдвол сөрөг жишээний trace-ийг өгдөг.

## Нэмэлт даалгавар: AI өнцөг (GitHub Copilot)

Тэмдэглэл: энэ хэсгийг Хэсэг A–D-г хийж дууссаны **дараа** гүйцэтгэсэн. Copilot-д зөвхөн кодын толгойн
спецификацийг өгч, (1) «Mermaid stateDiagram гарга», (2) «энэ машинд байж болох инвариантуудыг санал болго»
гэж асуусан.

<details>
<summary>Copilot-ын гаргасан диаграм</summary>

```mermaid
stateDiagram-v2
    [*] --> IDLE: new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT: new GumballMachine(n) [n == 0]
    IDLE --> READY: insertCoin [true] / зоос хүлээн авна, hasCoin=true
    IDLE --> IDLE: ejectCoin [false] / үл тоомсорлоно
    IDLE --> IDLE: turnCrank [false] / үл тоомсорлоно
    IDLE --> IDLE: refill(n) [n > 0] / gumballs += n
    READY --> READY: insertCoin [false] / илүү зоосыг буцаана
    READY --> IDLE: ejectCoin [true] / зоос буцаана, hasCoin=false
    READY --> IDLE: turnCrank [gumballs > 1] / gumballs--, dispensed++, hasCoin=false
    READY --> SOLD_OUT: turnCrank [gumballs == 1] / gumballs--, dispensed++, hasCoin=false
    READY --> READY: refill(n) [n > 0] / gumballs += n
    SOLD_OUT --> SOLD_OUT: insertCoin [false] / зоосыг шууд буцаана
    SOLD_OUT --> SOLD_OUT: ejectCoin [false] / үл тоомсорлоно
    SOLD_OUT --> SOLD_OUT: turnCrank [false] / үл тоомсорлоно
    SOLD_OUT --> IDLE: refill(n) [n > 0] / gumballs += n
```

(Copilot-ын эх хариултад шилжилт бүрийн activity-д бүх талбарын утгыг бичсэн, мөн төлөв бүрд `note`
нэмсэн байсан; энд товчилж оруулав.)
</details>

Copilot-ын санал болгосон инвариантууд: `gumballs >= 0`; `dispensed >= 0`; `READY ⇔ hasCoin`
(мөн `IDLE/SOLD_OUT ⇒ !hasCoin`); `SOLD_OUT ⇔ gumballs == 0`; `READY ⇒ gumballs > 0`; `dispensed`
буурахгүй, амжилттай `turnCrank` тутамд яг 1-ээр нэмэгдэнэ; эхний нөөц ба нийт нөхөн дүүргэлтийг
бүртгэвэл нөөц хадгалагдах инвариант.

| Шалгуур | Copilot | Миний диаграм |
|---------|---------|---------------|
| (1) Шилжилт алдсан / зохиосон уу | 13 + эхлэлийн 2 бүгд бий, зохиомол алга | 13 + 2 |
| (2) Guard зөв үү | `turnCrank [gumballs > 1]` / `[gumballs == 1]` зөв; харин буцаах утгыг `[true]`/`[false]` гэж guard-ын байранд бичсэн | буцаах утгыг `(true)`/`(false)` гэж activity-ийн ард бичсэн |
| (3) Үл тоомсорлогдох шилжилт | бүгдийг санасан (6 self-loop) | бүгд, нэг сумнд нэгтгэсэн |

**Дүгнэлт.** Copilot-ын диаграм бүтцийн хувьд бүрэн бөгөөд шилжилт алдаагүй, зохиогоогүй; `turnCrank`-ийн
хоёр guard-ыг ч зөв салгасан. Гол алдаа нь тэмдэглэгээнд: `insertCoin [true]`, `ejectCoin [false]` гэж
методын буцаах утгыг guard (нөхцөл) мэт бичсэн нь `event [guard] / activity` утгыг алдагдуулж,
«шилжилт зөвхөн нөхцөл true үед явагдана» гэж буруу уншигдана. Сонирхолтой нь Copilot
`READY --> SOLD_OUT` дээр `hasCoin=false` гэж бичсэн — энэ нь яг starter кодонд мартагдсан, checker-ийн
олсон алдаа бөгөөд AI спецификаци дээр зөв ажилласан ч кодыг шалгахгүй тул алдааг өөрөө илрүүлэхгүй.
Инвариантын хувьд Copilot I1–I3-ыг бүгд олсон; `READY ⇒ gumballs > 0` нь I1 ба I2-оос шууд гарах тул шинэ
биш, `dispensed >= 0` нь үнэн ч сул. Харин **шинэ утгатай** хоёр санал гаргасан: (а) `dispensed` нь
амжилттай `turnCrank` тутамд яг 1-ээр өсөх (энэ нь төлөвийн биш, шилжилтийн шинж тул бидний checker-т
өмнөх/дараах төлөвийг харьцуулах шалгалт нэмж байж шалгана), (б) нөөц хадгалагдах инвариант
`эхний бохь + нийт refill = gumballs + dispensed` — энэ нь I1–I3-ын барьж чадахгүй `dispensed`-ийн буруу
тоололтыг илрүүлэх байсан. Иймд AI нь инвариантын санаа гаргахад хэрэгтэй боловч түүний гаралтыг
тэмдэглэгээ, илүүдэл, утгын хувьд хүн заавал тулгаж шалгах шаардлагатай.

## Репозиторийн бүтэц

```text
lab12-fsm/
├── .gitignore
├── pom.xml
├── README.md
├── results/
│   ├── mvn-test-B.txt
│   ├── checker-bug.txt
│   ├── mvn-test-regression-red.txt
│   ├── checker-clean.txt
│   └── mvn-test-final.txt
└── src/
    ├── main/java/mn/edu/must/sqat/GumballMachine.java
    └── test/java/mn/edu/must/sqat/
        ├── GumballMachineTest.java
        └── ExplorerTest.java
```
