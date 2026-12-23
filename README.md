# App limit

Telefondagi ilovalarni (masalan, Instagram) kunlik vaqt bilan cheklaydigan shaxsiy Android ilova. Java o'rganish uchun qadam-baqadam yozilgan.

| Bosh ekran | Tungi rejim | Limit tugaganda |
|:---:|:---:|:---:|
| <img src="screenshots/1-bosh-ekran-kunduzgi.png" width="250" alt="Bosh ekran: bugungi umumiy vaqt va ilovalar ro'yxati"> | <img src="screenshots/2-bosh-ekran-tungi.png" width="250" alt="Bosh ekran tungi rejimda"> | <img src="screenshots/3-limit-tugagan-qizil-chiziq.png" width="250" alt="Limiti tugagan ilova ostida qizil chiziq"> |
| Bugungi umumiy vaqt va ilovalar | Telefon tungi rejimda bo'lsa | Limit tugasa, chiziq qizaradi |

| Bloklash oynasi | Bloklash, tungi rejim | Haftalik statistika |
|:---:|:---:|:---:|
| <img src="screenshots/4-bloklash-kunduzgi.png" width="250" alt="Bugungi limit tugadi oynasi"> | <img src="screenshots/5-bloklash-tungi.png" width="250" alt="Bugungi limit tugadi oynasi tungi rejimda"> | <img src="screenshots/6-statistika.png" width="250" alt="Oxirgi 7 kunning ustunli diagrammasi va eng ko'p ishlatilgan ilovalar"> |
| Ilova ochilganda shu oyna chiqadi | Yarim tungacha qolgan vaqt ham ko'rinadi | 7 kunlik diagramma va kunning ilovalari |

Skrinshotlarda tepada Accessibility ruxsati so'ralmoqda: u yoqilgach, bu panel yo'qoladi. Statistika skrinshoti yangi emulatorda olingan, unda tarix faqat bir kunlik, shuning uchun bitta ustun to'lgan. Clock'ga sinov uchun vaqtincha 1 daqiqalik limit qo'yilgan. Ilovaning o'zida faqat 30, 60 va 120 daqiqa tanlanadi.

## Yuklab olish

Tayyor APK: [Releases](https://github.com/RabbimovaIroda/app-limit/releases/latest) bo'limidagi eng yangi `app-limit-….apk` fayli. O'rnatish yo'riqnomasi reliz sahifasida. Yangi versiya eskisining ustidan o'rnatiladi, limitlar saqlanib qoladi.

## Imkoniyatlar

- O'rnatilgan ilovalar nomi va ikonkasi bilan, alifbo tartibida ko'rsatiladi.
- Istalgan ilovaga 30, 60 yoki 120 daqiqalik kunlik limit qo'yiladi.
- Tepada barcha ilovalarning bugungi umumiy vaqti ko'rsatiladi ("Bugun jami").
- Har bir ilova bugun necha daqiqa ishlatilgani ko'rsatiladi. Hisob har kuni yarim tunda noldan boshlanadi.
- Limit qo'yilgan ilova ostidagi chiziq limitning qancha qismi ishlatilganini ko'rsatadi. Limit tugaganda u qizarib qoladi.
- Limit tugagach, ilova ochilganda "Bugungi limit tugadi" oynasi chiqadi. Ilova ochiq turgan paytda vaqt tugasa ham shunday bo'ladi. Oynada ilova ikonkasi va yarim tungacha qolgan vaqt ko'rinadi.
- **Haftalik statistika:** "Bugun jami" kartasini bossangiz, oxirgi 7 kunning ustunli diagrammasi ochiladi. Haftalik jami va kunlik o'rtacha ko'rsatiladi. Ustunni bossangiz, o'sha kuni eng ko'p ishlatilgan ilovalar chiqadi.
- Kunduzgi va tungi rejim: ranglar telefon sozlamasiga qarab o'zgaradi.
- Limitni kamaytirish darhol kuchga kiradi. Oshirish yoki olib tashlash esa ertasi kundan ishlaydi: ro'yxatda "ertadan: 120 daqiqa" kabi ko'rinadi.
- Telefon (qo'ng'iroq) va Sozlamalar hech qachon to'silmaydi, shuning uchun ro'yxatda ham ko'rinmaydi.

## Ishga tushirish

1. Loyihani Android Studio'da oching.
2. Emulator yoki telefonni tanlang (Android 7.0 va undan yuqori).
3. **Run** tugmasini bosing.
4. Ilova tepasidagi **Ruxsat berish** tugmasi orqali ikkala ruxsatni yoqing.

## Ruxsatlar

| Ruxsat | Nima uchun |
|---|---|
| **Usage Access** | Ilovalar bugun qancha ishlatilganini o'qish |
| **Accessibility** | Ilova ochilganini sezib, uni to'sish. Xizmat ekrandagi matnlarni o'qimaydi |

Accessibility tugmasi bosilmasa: Sozlamalar → Ilovalar → App limit → ⋮ → **Allow restricted settings**.

Android 11+ da ilovalar ro'yxatini ko'rish uchun manifestda `<queries>` ishlatilgan. Barcha ilovalarni ko'radigan `QUERY_ALL_PACKAGES` ruxsati kerak emas.

## Kod tuzilishi

`app/src/main/java/com/example/myapplication/` papkasida:

| Fayl | Vazifasi |
|---|---|
| `MainActivity.java` | Asosiy ekran: ilovalar ro'yxati, limit tanlash, ruxsat so'rash |
| `AppListAdapter.java` | Ro'yxatning har bir qatorini to'ldiradi |
| `LimitStore.java`, `LimitRules.java` | Limitlarni saqlaydi va qachon kuchga kirishini hal qiladi |
| `UsageReader.java`, `UsageCalculator.java` | Foydalanish vaqtini kunlarga bo'lib hisoblaydi |
| `BlockerService.java` | Fonda ishlaydi va limiti tugagan ilovani to'sadi |
| `BlockActivity.java` | "Bugungi limit tugadi" oynasi |
| `StatsActivity.java` | Haftalik statistika ekrani |
| `WeekChartView.java` | Ustunli diagramma: kutubxonasiz, `Canvas`ga o'zimiz chizamiz |
| `StatsAppAdapter.java` | Tanlangan kunning ilovalari ro'yxati |
| `AppRepository.java` | Ilovalar ro'yxatini yuklaydi (ikkala ekran uchun umumiy) |
| `TimeText.java` | Daqiqalarni "1 soat 15 daqiqa" ko'rinishiga keltiradi |

## Testlar

- **Hisob-kitob:** Android Studio'da `app/src/test` papkasini o'ng tugma bilan bosing va **Run Tests**ni tanlang.
- **Limitlar xotirasi:** `app/src/androidTest` papkasini xuddi shunday ishga tushiring, buning uchun emulator yoki telefon kerak. Android Studio test tugagach ilovani o'chirib yuborishi mumkin, shunda ruxsatlarni qayta yoqasiz.
- **Telefonning o'zini tekshirish:** [TESTING.md](TESTING.md).

## Ma'lum cheklovlar

- Ruxsatni o'chirib, ilovani o'chirib tashlab yoki telefon sanasini o'zgartirib, cheklovni chetlab o'tish mumkin. Ilova o'zini nazorat qilish uchun mo'ljallangan, majburlash uchun emas.
- Kichik oynada (picture-in-picture) ko'rilgan video vaqti hisoblanmaydi.
- Statistika Android'ning foydalanish tarixidan olinadi. Telefon tarixni qisqaroq saqlasa, eski kunlar 0 bo'lib ko'rinadi. Kunlik o'rtacha ma'lumot bor birinchi kundan boshlab hisoblanadi.
- Ba'zi telefonlar (Xiaomi, Huawei, Oppo) fondagi xizmatni o'chirib qo'yishi mumkin. Batafsil: [TESTING.md](TESTING.md).
