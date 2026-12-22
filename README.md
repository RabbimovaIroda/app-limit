# App limit

Telefondagi ilovalarni (masalan, Instagram) kunlik vaqt bilan cheklaydigan shaxsiy Android ilova. Java o'rganish uchun qadam-baqadam yozilgan.

| Ilovalar ro'yxati | Limit tanlash | Limit tugaganda |
|:---:|:---:|:---:|
| <img src="docs/screenshots/list.png" width="250" alt="Ilovalar ro'yxati: har birida bugungi vaqt va kunlik limit"> | <img src="docs/screenshots/dialog.png" width="250" alt="Chrome uchun limit tanlash oynasi"> | <img src="docs/screenshots/block.png" width="250" alt="Bugungi limit tugadi oynasi"> |
| Har bir ilova ostida bugungi vaqt va limit | Limitsiz, 30, 60 yoki 120 daqiqa | Limiti tugagan ilova to'siladi |

To'sish ekrani skrinshoti uchun sinov maqsadida vaqtincha 1 daqiqalik limit qo'yilgan. Ilovaning o'zida faqat 30, 60 va 120 daqiqa tanlanadi.

## Yuklab olish

Tayyor APK: [Releases](https://github.com/RabbimovaIroda/app-limit/releases/latest) bo'limidagi `app-limit-1.0.apk`. O'rnatish yo'riqnomasi reliz sahifasida.

## Imkoniyatlar

- O'rnatilgan ilovalar nomi va ikonkasi bilan, alifbo tartibida ko'rsatiladi.
- Istalgan ilovaga 30, 60 yoki 120 daqiqalik kunlik limit qo'yiladi.
- Har bir ilova bugun necha daqiqa ishlatilgani ko'rsatiladi. Hisob har kuni yarim tunda noldan boshlanadi.
- Limit tugagach, ilova ochilganda "Bugungi limit tugadi" oynasi chiqadi. Ilova ochiq turgan paytda vaqt tugasa ham shunday bo'ladi.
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
| `UsageReader.java`, `UsageCalculator.java` | Bugungi foydalanish vaqtini hisoblaydi |
| `BlockerService.java` | Fonda ishlaydi va limiti tugagan ilovani to'sadi |
| `BlockActivity.java` | "Bugungi limit tugadi" oynasi |

## Testlar

- **Hisob-kitob:** Android Studio'da `app/src/test` papkasini o'ng tugma bilan bosing va **Run Tests**ni tanlang.
- **Limitlar xotirasi:** `app/src/androidTest` papkasini xuddi shunday ishga tushiring, buning uchun emulator yoki telefon kerak. Android Studio test tugagach ilovani o'chirib yuborishi mumkin, shunda ruxsatlarni qayta yoqasiz.
- **Telefonning o'zini tekshirish:** [TESTING.md](TESTING.md).

## Ma'lum cheklovlar

- Ruxsatni o'chirib, ilovani o'chirib tashlab yoki telefon sanasini o'zgartirib, cheklovni chetlab o'tish mumkin. Ilova o'zini nazorat qilish uchun mo'ljallangan, majburlash uchun emas.
- Kichik oynada (picture-in-picture) ko'rilgan video vaqti hisoblanmaydi.
- Ba'zi telefonlar (Xiaomi, Huawei, Oppo) fondagi xizmatni o'chirib qo'yishi mumkin. Batafsil: [TESTING.md](TESTING.md).
