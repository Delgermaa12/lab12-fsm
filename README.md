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
