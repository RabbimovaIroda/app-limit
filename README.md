# App limit

Telefondagi ilovalarni (masalan, Instagram) kunlik vaqt bilan cheklaydigan shaxsiy Android ilova. Java o'rganish uchun qadam-baqadam yozilmoqda.

## Holati

- [x] 1. O'rnatilgan ilovalar ro'yxati (nomi va ikonkasi)
- [x] 2. Ilovaga kunlik limit tanlash: 30, 60 yoki 120 daqiqa
- [x] 3. Ilova bugun qancha ishlatilganini hisoblash
- [x] 4. Limit tugaganda ilovani to'sish
- [x] 5. Limitni oshirish faqat ertasi kundan kuchga kirishi
- [x] 6. Sinov: avtomatik testlar va [haqiqiy telefonda tekshirish ro'yxati](TESTING.md)

Limit tugagach, ilova ustida "Bugungi limit tugadi" oynasi chiqadi. Limitni kamaytirish darhol, oshirish yoki olib tashlash esa ertasi kundan kuchga kiradi. Qo'ng'iroq ilovasi va Sozlamalar hech qachon to'silmaydi.

## Ishga tushirish

1. Loyihani Android Studio'da oching.
2. Emulator yoki telefonni tanlang (Android 7.0 va undan yuqori).
3. **Run** tugmasini bosing.

## Testlar

- Hisob-kitob: Android Studio'da `app/src/test` papkasini o'ng tugma bilan bosib, **Run Tests**.
- Limitlar xotirasi (emulator yoki telefon kerak): `app/src/androidTest` papkasini xuddi shunday ishga tushiring.
- Telefonning o'zini tekshirish: [TESTING.md](TESTING.md).

## Ruxsatlar

**Usage Access**: ilovalar bugun qancha ishlatilganini o'qish uchun. Ilovadagi "Ruxsat berish" tugmasi Sozlamalarni ochadi, ruxsatni o'sha yerda yoqasiz.

**Accessibility**: ilova ochilganini sezib, uni to'sish uchun. Xizmat ekrandagi matnlarni o'qimaydi.

Android 11+ da ilovalar ro'yxatini ko'rish uchun manifestda `<queries>` ishlatilgan.
