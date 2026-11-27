# Лаб 11: Mutation testing: PIT-ээр тестийн чанараа хэмжих

**Овог нэр:** Д.Гантогтох
**Оюутны код:** B242270139

## Орчин

```
PS C:\f.csa313\lab11-pit> java -version
java version "25.0.2" 2026-01-20 LTS
Java(TM) SE Runtime Environment (build 25.0.2+10-LTS-69)
Java HotSpot(TM) 64-Bit Server VM (build 25.0.2+10-LTS-69, mixed mode, sharing)

PS C:\f.csa313\lab11-pit> mvn -version
Apache Maven 3.9.12 (848fbb4bf2d427b72bdb2471c22fced7ebd9a7a1)
Maven home: C:\Program Files\apache-maven-3.9.12
Java version: 25.0.2, vendor: Oracle Corporation, runtime: C:\Program Files\Java\jdk-25.0.2
Default locale: en_US, platform encoding: UTF-8
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

## Эхний хэмжилт

| Хэмжилт | Үр дүн |
|---|---|
| JaCoCo Line Coverage | 100% (25/25) |
| JaCoCo Branch Coverage | 92% (38/41) |
| PIT Mutation Coverage | **27% (17/63 killed)** |
| PIT Test Strength | 27% |

![JaCoCo](images/jacoco-start.png)

![PIT start](images/pit-start.png)

Бүтэн гаралт: [`results/pit-start.txt`](results/pit-start.txt), [`results/mvn-verify-start.txt`](results/mvn-verify-start.txt), [`results/jacoco-start.csv`](results/jacoco-start.csv)

### Ажиглалт

Line coverage 100% (25/25) байхад Mutation Coverage ердөө 27% (17/63) байна. Энэ зөрүү нь тест бүх мөрийг *ажиллуулж* байгаа ч үр дүнг нь *шалгахгүй* байгааг харуулна. `assertNotNull`, `assertTrue(муж)` зэрэг сул assertion нь кодын зан төлөвийг өөрчилсөн мутантыг илрүүлж чадахгүй. Иймд coverage нь "код ажилласан эсэх", mutation score нь "тест алдааг барьж чадах эсэх"-ийг хэмждэг.

## Хэсэг A: Амьд мутантуудын ангилал

PIT-ийн CSV ([`results/pit-start-mutations.csv`](results/pit-start-mutations.csv)) дахь 46 амьд (SURVIVED) мутантыг ангилав.

| Мөр | Мутаци (PIT-ийн тайлбар) | Тоо | Ангилал | Үндэслэл | Арга хэмжээ |
|---|---|---|---|---|---|
| 20 | changed conditional boundary (`score < 0` → `<= 0`, `score > 100` → `>= 100`) | 2 | Тест дутуу | 0 ба 100 нь хүчинтэй оноо тул мутант тэдгээрийг буруугаар exception шидүүлдэг, гэвч тест 0, 100-г шалгадаггүй. | `letterGrade(0)` = "F", `letterGrade(100)` = "A" |
| 23–26 | changed conditional boundary (`>=` → `>`) | 4 | Тест дутуу | 90/80/70/60 яг заагт үсэг дүн өөрчлөгддөг, тест зөвхөн заагаас хол утга (95, 85…) ашигласан. | 90, 89.99, 80, 79.99, 70, 69.99, 60, 59.99 тест |
| 23–26 | removed conditional (ORDER_IF ×4, ORDER_ELSE ×4) | 8 | Тест дутуу | Салаа үргэлж эсвэл хэзээ ч биелэхгүй болоход буцах үсэг өөрчлөгддөг, `assertNotNull` үүнийг мэдэхгүй. | `assertEquals("A", …)` гэх мэт яг утга |
| 23–27 | replaced return value with "" (EMPTY_RETURNS) | 5 | Тест дутуу | `""` нь null биш тул `assertNotNull` өнгөрдөг боловч буцах утга бодитоор буруу болно. | Үсэг бүрт `assertEquals` |
| 36 | switch mutation (SWITCH) | 1 | Тест дутуу | Нэг case default руу шилжихэд голч буурдаг ч тест зөвхөн `0..4` мужийг шалгадаг. | `gpa` яг утгаар шалгана |
| 38, 40 | replaced `+` with `-` (MATH) | 2 | Тест дутуу | B, D дүнгийн оноо хасагдсан ч үр дүн `0..4` мужид үлдэж, тест анзаардаггүй. | B, D бүхий массив дээр яг голч |
| 44 | replaced double return with 0 (PRIMITIVE_RETURNS) | 1 | Тест дутуу | Үргэлж 0.0 буцаах нь `0..4` мужид таардаг. | `assertEquals(3.5, gpa(...), 1e-9)` гэх мэт |
| 48 | changed conditional boundary (`gpa < 0` → `<= 0`, `credits < 0` → `<= 0`) | 2 | Тест дутуу | gpa=0, credits=0 нь хүчинтэй хязгаар боловч тестэд байхгүй. | `scholarship(0, 0, false)` throw хийхгүй, `scholarship(3.0, 0, false)` = 50 |
| 48 | removed conditional (ORDER_IF) | 1 | Тест дутуу | Оролтын шалгалтын нэг дэд нөхцөл хасагдсан ч түүнийг барих тест байхгүй. | Сөрөг gpa, сөрөг credits тус бүр throw |
| 51 | removed conditional (EQUAL_IF, EQUAL_ELSE) | 2 | Тест дутуу | `hasViolation` үргэлж эсвэл хэзээ ч үнэн болсон ч үр дүн (0 эсвэл 100) `0..100` мужид үлддэг. | `scholarship(4.0, 20, true)` = 0, `(4.0, 20, false)` = 100 |
| 52–54 | changed conditional boundary (`>=` → `>`) | 5 | Тест дутуу | 3.8/15, 3.4/12, 3.0 заагт тест байхгүй. | Заагийн яг утгаар тест |
| 52–54 | removed conditional (ORDER_IF ×5, ORDER_ELSE ×5) | 10 | Тест дутуу | Дүрмийн салаа хасагдахад хувь (100/70/50/0) өөрчлөгддөг, тест зөвхөн муж шалгадаг. | Хувь бүрийг `assertEquals` |
| 52–54 | replaced int return with 0 (PRIMITIVE_RETURNS) | 3 | Тест дутуу | 0 нь `0..100` мужид таарна. | 100, 70, 50-г яг шалгана |

Нийт: 2+4+8+5+1+2+1+2+1+2+5+10+3 = **46** амьд мутант.

**Equivalent мутант олдсонгүй.** Бүх амьд мутант бодит зан төлөвийг өөрчилдөг тул тест дутууд тооцлоо.

## Хэсэг B: Тестүүдээ хүчтэй болгох

Хэмжилт бүрийг `mvn clean`-ийн дараа цэвэр build дээр хийсэн.

| Хэмжилт | Killed | Mutation Coverage | Test Strength | Файл |
|---|---|---|---|---|
| Эхлэл | 17/63 | 27% | 27% | `results/pit-start.txt` |
| B1 (assertion-ууд яг утгатай) | 45/63 | 71% | 71% | `results/pit-B1.txt` |
| B2 (зааг утгын тестүүд) | 63/63 | **100%** | 100% | `results/pit-B2.txt` |

**B1:** `assertNotNull`, `assertTrue(муж)` шалгалтуудыг `assertEquals`-оор сольж яг үсэг дүн, голч, хувийг шалгасан. Үр дүнд return value (EMPTY_RETURNS, PRIMITIVE_RETURNS), MATH, SWITCH, EQUAL_IF/ELSE мутантууд алагдаж 27% → 71% болсон. Үлдсэн 18 амьд мутант нь заагийн (`>=` → `>`, 13 ширхэг) мутант ба `scholarship`-ийн мөр 48, 52, 53 дахь ORDER_IF (5 ширхэг) мутант байсан. Эхнийх нь заагийн утгын тест дутууг, хоёр дахь нь оролтын шалгалт болон `gpa >= 3.8 && credits >= 15`, `gpa >= 3.4 && credits >= 12` нөхцлийн дэд нөхцөл бүрийг тусад нь шалгах тест дутууг заасан ([`results/pit-B1-mutations.csv`](results/pit-B1-mutations.csv)).

**B2:** 90/89.99, 80/79.99, 70/69.99, 60/59.99, 0, 100 заагийн тест, scholarship-ийн 3.8/15, 3.4/12, 3.0 заагууд, оролтын хязгаар (gpa 0 ба 4, credits 0), `hasViolation`-ийн тест, gpa-гийн switch-ийн бүх үсэг дүнгийн тест нэмж 71% → 100% болсон. Амьд мутант үлдсэнгүй ([`results/pit-B2-mutations.csv`](results/pit-B2-mutations.csv)), иймд equivalent гэж ангилах мутант олдсонгүй.

Зорилт (Mutation Coverage ≥ 85%) биелсэн.

![PIT final](images/pit-final.png)

*Тэмдэглэл:* `mvn test` дээр JaCoCo 0.8.12 нь Java 25-ын JDK классыг тоолж чадахгүй гэсэн анхааруулга (`Unsupported class file major version 69`) гардаг. Энэ нь зөвхөн JDK-ийн классууд дээр бөгөөд тестийн үр дүн болон PIT-д нөлөөлөхгүй.

## Хэсэг C: Гар мутаци

### C1. `gpa >= 3.8` → `gpa > 3.8`

`scholarship()`-ийн `if (gpa >= 3.8 && credits >= 15) return 100;` мөрийг гараар `gpa > 3.8` болгож `mvn test` ажиллуулсан ([`results/mvn-test-manual-mutant.txt`](results/mvn-test-manual-mutant.txt)).

- Унасан тест: `ScholarshipCalculatorTest.scholarship_thresholdBoundaries` (мөр 99)
- Алдааны мөр: `expected: <100> but was: <70>`

B2-д нэмсэн `scholarship_thresholdBoundaries` тест `scholarship(3.8, 15, false)` = 100 гэж яг заагт шалгадаг тул мутантыг барьсан. B2-ийн өмнөх сул багц дээр энэ мутант амьд үлддэг байсан (PIT-ийн CONDITIONALS_BOUNDARY мутант). Мутацитай кодыг `git restore src/main`-аар буцааж, commit хийгээгүй.

### C2. Өөрийн equivalent мутант

Мутаци: `gpa()` доторх `default: break;` → `default: total += 0; break;`. `mvn clean test`-ээр шалгахад бүх 11 тест амжилттай өнгөрсөн ([`results/mvn-test-equivalent-mutant.txt`](results/mvn-test-equivalent-mutant.txt)).

F дүнгийн салаанд `total += 0` нэмэх нь `total`-ийн утгыг өөрчлөхгүй тул `gpa()`-ийн буцаах утга, бусад гаж нөлөө ямар ч оролтод адил хэвээр үлдэнэ. Зан төлөв ижил тул ямар ч тест энэ мутантыг барьж чадахгүй, энэ нь equivalent мутант юм.


## Дүгнэлт

Line coverage нь тест кодын мөрийг *ажиллуулсан* эсэхийг, mutation score нь кодын зан төлөв өөрчлөгдөхөд тест *алдааг барьж чадах* эсэхийг хэмждэг. Эхлэлийн багц Line 100% (25/25) байсан ч Mutation Coverage ердөө 27% (17/63) байсан нь энэ хоёр хэмжүүр бие даасан гэдгийг харуулна. Сул `assertNotNull`, `assertTrue(муж)` шалгалтууд кодыг дайрдаг боловч утгыг шалгадаггүй тул ихэнх мутант амьд үлдсэн. B1-д assertion-уудыг яг утгатай болгоход 71%, B2-д зааг утгын тест нэмэхэд 100% (63/63) болсон бөгөөд `>=` → `>` төрлийн мутантыг зөвхөн яг заагийн утгатай тест барьдаг нь харагдсан. Хэсэг C-д `gpa >= 3.8`-г `>` болгоход `scholarship_thresholdBoundaries` тест унасан нь сайжруулсан багц жинхэнэ алдааг барьж байгааг батлав. `total += 0` гэх мэт equivalent мутантыг ямар ч тест барихгүй тул заримдаа 100% хүрэхгүй байх нь хэвийн, гэхдээ "equivalent" гэж зарлахаасаа өмнө зан төлөв үнэхээр ижил эсэхийг болгоомжтой шалгах ёстой. AI-аар тест бичүүлбэл coverage өндөр, бүрэн харагдах боловч заагийн утга, яг буцаах утгыг орхигдуулж болдог. Иймд AI-ийн бичсэн тестийг mutation score-оор (PIT) заавал шалгаж, амьд мутант бүрийг үнэлэх нь тестийн жинхэнэ чанарын баталгаа болно.