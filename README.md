# App limit

Telefondagi ilovalarni (masalan, Instagram) kunlik vaqt bilan cheklaydigan va kerak paytda darhol bloklaydigan shaxsiy Android ilova. Java o'rganish uchun qadam-baqadam yozilgan.

| Bloklash | Pomodoro | Jadval |
|:---:|:---:|:---:|
| <img src="screenshots/10-bloklash.png" width="250" alt="Bloklash tabi: Tezkor bloklash kartasi va ikkita faol jadval"> | <img src="screenshots/11-pomodoro.png" width="250" alt="Pomodoro oynasi: fokus 25, tanaffus 5 daqiqa, 4 tsikl"> | <img src="screenshots/12-jadval.png" width="250" alt="Jadval tahrirlash: nom, belgi, ilovalar, vaqt va hafta kunlari"> |
| Tezkor bloklash va jadvallar | Fokus, tanaffus va tsikllar | Vaqt, kunlar va ilovalar |

| Strict Mode | Insights | Profil |
|:---:|:---:|:---:|
| <img src="screenshots/13-strict-mode.png" width="250" alt="Strict Mode yoqilgan: 5 daqiqa kutish usuli va nimalar himoyalanishi"> | <img src="screenshots/14-insights.png" width="250" alt="Insights: bugungi seanslar, fokus vaqti va 7 kunlik diagramma"> | <img src="screenshots/15-profil.png" width="250" alt="Profil: ruxsatlar holati, kunlik maqsad va versiya"> |
| Bloklarni to'xtatish qiyinlashadi | Seanslar va fokus vaqti | Ruxsatlar, maqsad, versiya |

| Bosh ekran | Tungi rejim | Limit tugaganda |
|:---:|:---:|:---:|
| <img src="screenshots/1-bosh-ekran-kunduzgi.png" width="250" alt="Bosh ekran: bugungi umumiy vaqt va ilovalar ro'yxati"> | <img src="screenshots/2-bosh-ekran-tungi.png" width="250" alt="Bosh ekran tungi rejimda"> | <img src="screenshots/3-limit-tugagan-qizil-chiziq.png" width="250" alt="Limiti tugagan ilova ostida qizil chiziq"> |
| Kunlik maqsad doirasi va ilovalar | Telefon tungi rejimda bo'lsa | Limit tugasa, chiziq qizaradi |

| Bloklash oynasi | Bloklash, tungi rejim | Haftalik statistika |
|:---:|:---:|:---:|
| <img src="screenshots/4-bloklash-kunduzgi.png" width="250" alt="Bugungi limit tugadi oynasi"> | <img src="screenshots/5-bloklash-tungi.png" width="250" alt="Bugungi limit tugadi oynasi tungi rejimda"> | <img src="screenshots/6-statistika.png" width="250" alt="Statistika, Hafta: kun bo'yicha o'rtacha, kategoriyalar bo'yicha rangli ustunlar va o'rtacha chiziq"> |
| Ilova ochilganda shu oyna chiqadi | Yarim tungacha qolgan vaqt ham ko'rinadi | Hafta: rangli ustunlar va o'rtacha |

| Limit oynasi | Ilova sahifasi | Statistika: Kun |
|:---:|:---:|:---:|
| <img src="screenshots/7-limit-oynasi.png" width="250" alt="Pastdan chiqadigan limit oynasi: 30, 60, 120 tugmalari va daqiqa yozish maydoni"> | <img src="screenshots/8-ilova-tafsiloti.png" width="250" alt="Bitta ilova sahifasi: bugungi vaqt, limit va 7 kunlik diagramma"> | <img src="screenshots/9-statistika-kun.png" width="250" alt="Statistika, Kun: 7 kunlik mini diagramma va 24 soatlik diagramma"> |
| Tayyor variant yoki istalgan daqiqa | Qatorni bossangiz ochiladi | Kun: 7 kun va 24 soat |

Skrinshotlar emulatorda olingan. Limit va statistika skrinshotlarida tarix faqat bir kunlik, shuning uchun diagrammada bitta ustun to'lgan; ranglarni ko'rsatish uchun Clock, Files va YouTube'ga 1–3 daqiqalik limit qo'yilgan. Insights skrinshotida namuna seanslar ishlatilgan.

## Yuklab olish

Tayyor APK: [Releases](https://github.com/RabbimovaIroda/app-limit/releases/latest) bo'limidagi eng yangi `app-limit-….apk` fayli. O'rnatish yo'riqnomasi reliz sahifasida. Yangi versiya eskisining ustidan o'rnatiladi, limitlar saqlanib qoladi.

## Imkoniyatlar

Ilova pastki menyuda to'rt bo'limdan iborat: **Bloklash**, **Strict Mode**, **Insights** va **Profil**.

### Bloklash (1.5 da qo'shildi)

- **Tezkor bloklash:** bir marta tanlangan ilovalar (qidiruv va "Hammasini tanlash" bilan) "Boshlash" bosilishi bilan yopiladi va "To'xtatish" bosilmaguncha yopiq turadi. Tepada qolgan vaqt nishoni ko'rinadi.
- **Taymer:** 15, 30, 60, 120 daqiqa yoki istalgan vaqtga bloklash. Vaqt tugasa, ilovalar o'zi ochiladi.
- **Pomodoro:** fokus (15/25/45/50 daqiqa) va tanaffus (5/10/15 daqiqa) almashib keladi, 1–8 tsikl. Fokusda ilovalar yopiq, tanaffusda ochiq. Bosqich almashganda ilova yopiq bo'lsa ham bildirishnoma keladi, unda qolgan vaqt orqaga sanaladi.
- **Jadvallar:** masalan, ish kunlari 09:00–17:00 da tanlangan ilovalar yopiq. Yarim tundan o'tadigan (22:00–07:00) va butun kunlik jadval ham bo'ladi.
- **Ochish soni limiti:** ilovani kuniga necha marta ochish mumkinligi (1–100). Hisob har kuni yarim tunda nolga tushadi.
- Har bir jadval kartasida holat ("17:00 gacha faol", "3/5 ochish qoldi"), "..." menyusida tahrirlash, 1 soatga yoki bugun oxirigacha to'xtatish, qayta yoqish va o'chirish.
- Bir ilovaga bir nechta qoida tushsa, eng uzoq to'sadigani qo'llanadi. To'siq ekrani sababini yozadi: "Ish vaqti jadvali bo'yicha yopilgan · 17:00 gacha".
- Hammasi telefonda saqlanadi: ilova yopilsa yoki telefon qayta yoqilsa ham bloklash davom etadi.

### Strict Mode

- Yoqilganda bloklashni zaiflashtiradigan amallar (to'xtatish, jadvalni tahrirlash yoki o'chirish, limitni oshirish, Strict Mode'ni o'chirish) uchun tasdiq so'raladi: **PIN kod** (4–6 raqam) yoki **5 daqiqa kutish**.
- PIN telefonda ochiq holda saqlanmaydi (faqat xeshi). 5 marta noto'g'ri kiritilsa, 1 daqiqa qulf. PIN unutilsa, 30 daqiqa kutish.
- Bu yumshoq himoya: Device Admin ishlatilmaydi, shuning uchun ruxsatni o'chirib yoki ilovani o'chirib tashlab baribir chetlab o'tish mumkin.

### Insights va Profil

- **Insights:** bugungi bloklash seanslari, fokus vaqti va eng uzun seans; so'nggi 7 kunlik fokus diagrammasi (tezkor bloklash va pomodoro alohida rangda); bugungi ekran vaqti va batafsil statistikaga havola.
- **Profil:** har bir ruxsatning holati va "Sozlash" tugmasi, kunlik maqsad, ilova versiyasi.

### Kunlik limitlar va statistika

- O'rnatilgan ilovalar nomi va ikonkasi bilan, alifbo tartibida ko'rsatiladi.
- Istalgan ilovaga kunlik limit qo'yiladi: 30, 60, 120 daqiqa yoki o'zingiz yozgan istalgan son (1–1440). Limiti yo'q ilova yonida "+ Limit" tugmasi turadi.
- Tepadagi "Bugun jami" kartasida barcha ilovalarning bugungi umumiy vaqti va doira bor. **Kunlik maqsad** (⋮ menyusi, 1–4 soat) qo'yilsa, doira shu maqsadga nisbatan to'ladi va qancha qolgani yoziladi. Maqsad hech narsani to'smaydi, faqat ko'rsatadi.
- Har bir ilova bugun necha daqiqa ishlatilgani ko'rsatiladi. Hisob har kuni yarim tunda noldan boshlanadi.
- Limit qo'yilgan ilova ostidagi chiziq va foiz limitning qancha qismi ishlatilganini ko'rsatadi: 60% gacha yashil, 85% gacha sariq, undan keyin qizil.
- **Ilova sahifasi:** ro'yxatdagi qatorni bossangiz, shu ilovaning bugungi vaqti, limiti va oxirgi 7 kunlik diagrammasi ochiladi. Limitni shu yerdan ham o'zgartirish mumkin.
- Limit tugagach, ilova ochilganda "Bugungi limit tugadi" oynasi chiqadi. Ilova ochiq turgan paytda vaqt tugasa ham shunday bo'ladi. Oynada ilova ikonkasi va yarim tungacha qolgan vaqt ko'rinadi.
- **Statistika** ("Bugun jami" kartasini bosing), ikki rejimda:
  - **Hafta:** kun bo'yicha o'rtacha, o'tgan haftaga nisbatan foiz (yashil - kamaygan, qizil - oshgan), 7 kunlik ustunlar kategoriya ranglarida va yashil punktir o'rtacha chiziq.
  - **Kun:** tanlangan kunning vaqti, 7 kunlik mini diagramma (bosib boshqa kunni tanlash mumkin) va 24 soatlik diagramma.
  - Pastda: kategoriyalar bo'yicha vaqt, jami ekran vaqti va "Ko'p ishlatilgan" / "Kategoriyalar" ro'yxatlari.
  - Kategoriyalar: Ijtimoiy tarmoqlar, Utilitalar, Xarid va ko'ngilochar, Boshqa. Ilova toifasini uning o'zi e'lon qiladi (Android 8+); e'lon qilmaganlari "Boshqa"ga tushadi.
- Kunduzgi va tungi rejim: ranglar telefon sozlamasiga qarab o'zgaradi.
- TalkBack har bir qatorni bitta gap qilib o'qiydi ("Camera, bugun 9 daqiqa, kunlik limit 30 daqiqa, 30 foiz ishlatilgan"). "Animatsiyalarni o'chirish" yoqilgan bo'lsa, animatsiyalar ko'rsatilmaydi.
- Limitni kamaytirish darhol kuchga kiradi. Oshirish yoki olib tashlash esa ertasi kundan ishlaydi: ro'yxatda "ertadan: 120 daqiqa" kabi ko'rinadi. Strict Mode yoqilgan bo'lsa, buning uchun tasdiq ham kerak.
- Telefon (qo'ng'iroq) va Sozlamalar hech qachon to'silmaydi, shuning uchun ro'yxatda ham ko'rinmaydi.

## Ishga tushirish

1. Loyihani Android Studio'da oching.
2. Emulator yoki telefonni tanlang (Android 7.0 va undan yuqori).
3. **Run** tugmasini bosing.
4. Ilova tepasidagi **Ruxsat berish** tugmasi (yoki **Profil** bo'limi) orqali ruxsatlarni yoqing.

## Ruxsatlar

| Ruxsat | Nima uchun |
|---|---|
| **Usage Access** | Ilovalar bugun qancha ishlatilganini o'qish |
| **Accessibility** | Ilova ochilganini sezib, uni to'sish. Xizmat ekrandagi matnlarni o'qimaydi |
| **Bildirishnomalar** (Android 13+) | Pomodoro bosqichi almashganini aytish. Ixtiyoriy |
| **Aniq budilnik** (`USE_EXACT_ALARM`) | Pomodoro bosqichlari o'z vaqtida almashishi. O'rnatishda o'zi beriladi |
| **Telefon yoqilganda ishga tushish** | Qayta yoqilgandan keyin jadval va pomodoro budilniklarini tiklash |

Ilovada internet ruxsati yo'q: hech qanday ma'lumot telefondan chiqmaydi.

Accessibility tugmasi bosilmasa: Sozlamalar → Ilovalar → App limit → ⋮ → **Allow restricted settings**.

Android 11+ da ilovalar ro'yxatini ko'rish uchun manifestda `<queries>` ishlatilgan. Barcha ilovalarni ko'radigan `QUERY_ALL_PACKAGES` ruxsati kerak emas.

## Kod tuzilishi

`app/src/main/java/com/example/myapplication/` papkasida:

| Fayl | Vazifasi |
|---|---|
| `MainActivity.java` | Asosiy ekran: "Bugun jami" kartasi, kunlik maqsad, ruxsat banneri, ilovalar ro'yxati |
| `AppListAdapter.java` | Ro'yxatning har bir qatorini to'ldiradi (chiziq, foiz yoki "+ Limit") |
| `LimitSheet.java` | Pastdan chiqadigan limit oynasi (ikkala ekran uchun umumiy) |
| `AppDetailsActivity.java` | Bitta ilova sahifasi: bugungi vaqt, limit, 7 kunlik diagramma |
| `ProgressRingView.java` | Doira shaklidagi progress: `Canvas`ga chiziladi, animatsiya bilan |
| `UsageProgress.java`, `StatusColors.java` | Foizni hisoblaydi va yashil/sariq/qizil rangni tanlaydi |
| `GoalStore.java` | Kunlik maqsadni saqlaydi |
| `LimitStore.java`, `LimitRules.java` | Limitlarni saqlaydi va qachon kuchga kirishini hal qiladi |
| `UsageReader.java`, `UsageCalculator.java` | Foydalanish vaqtini kunlarga bo'lib hisoblaydi |
| `BlockerService.java` | Fonda ishlaydi: limit, tezkor bloklash, pomodoro, jadval va ochish limitini tekshirib, ilovani to'sadi |
| `BlockActivity.java` | To'siq oynasi: sababini (limit, bloklash, fokus, jadval, ochishlar) va qolgan vaqtni ko'rsatadi |
| `StatsActivity.java` | Statistika ekrani: "Hafta" va "Kun" rejimlari |
| `BarChartView.java` | Statistikadagi rangli ustunli diagrammalar (hafta, mini, 24 soat) |
| `WeekChartView.java` | Ilova sahifasidagi oddiy 7 kunlik diagramma |
| `StatsAppAdapter.java` | Statistika ro'yxati: ilovalar yoki kategoriyalar |
| `AppCategory.java`, `StatsMath.java` | Kategoriyalar, o'rtacha va o'zgarish foizi hisobi |
| `AppRepository.java` | Ilovalar ro'yxatini yuklaydi (ikkala ekran uchun umumiy) |
| `TimeText.java`, `DayNames.java` | "1 soat 15 daqiqa", "Bugun, 23-dekabr" kabi matnlar |
| `QuickBlockPanel.java`, `TimerSheet.java`, `AppPickerActivity.java` | Tezkor bloklash kartasi, taymer oynasi va ilova tanlash ekrani |
| `BlockSession.java`, `BlockStore.java` | Bloklash seansi, pomodoro va seanslar tarixini saqlaydi |
| `Pomodoro.java`, `PomodoroSheet.java`, `PomodoroAlarm.java`, `PomodoroNotifier.java` | Pomodoro: bosqichlar hisobi, sozlash oynasi, budilnik va bildirishnomalar |
| `BlockRule.java`, `RuleStore.java`, `RuleEngine.java`, `OpenCounter.java` | Jadval va ochish limiti qoidalari, ularni saqlash va qaysi biri ustunligini hal qilish |
| `RulesPanel.java`, `RuleEditorActivity.java`, `RuleText.java` | Jadval kartalari va tahrirlash ekrani |
| `RuleAlarms.java` | Jadval chegaralari va telefon qayta yoqilganda budilniklarni tiklash |
| `StrictPolicy.java`, `StrictStore.java`, `StrictGate.java`, `StrictPanel.java` | Strict Mode: PIN va kutish qoidalari, tasdiqlash oynalari, tab |
| `SessionStats.java`, `InsightsPanel.java` | Insights: seanslar va fokus vaqti hisobi |
| `ProfilePanel.java` | Profil: ruxsatlar holati, maqsad, versiya |

## Testlar

- **Hisob-kitob:** Android Studio'da `app/src/test` papkasini o'ng tugma bilan bosing va **Run Tests**ni tanlang.
- **Limitlar xotirasi:** `app/src/androidTest` papkasini xuddi shunday ishga tushiring, buning uchun emulator yoki telefon kerak. Android Studio test tugagach ilovani o'chirib yuborishi mumkin, shunda ruxsatlarni qayta yoqasiz.
- **Telefonning o'zini tekshirish:** [TESTING.md](TESTING.md).

## Ma'lum cheklovlar

- Ruxsatni o'chirib, ilovani o'chirib tashlab yoki telefon sanasini o'zgartirib, cheklovni chetlab o'tish mumkin. Ilova o'zini nazorat qilish uchun mo'ljallangan, majburlash uchun emas.
- Kichik oynada (picture-in-picture) ko'rilgan video vaqti hisoblanmaydi.
- Statistika Android'ning foydalanish tarixidan olinadi. Telefon tarixni qisqaroq saqlasa, eski kunlar 0 bo'lib ko'rinadi. Kunlik o'rtacha ma'lumot bor birinchi kundan boshlab hisoblanadi. O'tgan haftaga nisbatan foiz faqat o'tgan hafta ma'lumoti bo'lsa chiqadi.
- Ba'zi telefonlar (Xiaomi, Huawei, Oppo) fondagi xizmatni o'chirib qo'yishi mumkin. Profil bo'limida "Batareya cheklovisiz"ni yoqing. Batafsil: [TESTING.md](TESTING.md).
- Jadval budilniklari aniq emas: telefon uzoq uxlab yotganda bir necha daqiqa kechikishi mumkin. Lekin ilova ochilishi bilan tekshiruv darhol ishlaydi.
