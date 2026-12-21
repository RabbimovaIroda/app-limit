# App limit

Telefondagi ilovalarni (masalan, Instagram) kunlik vaqt bilan cheklaydigan shaxsiy Android ilova. Java o'rganish uchun qadam-baqadam yozilmoqda.

## Holati

- [x] 1. O'rnatilgan ilovalar ro'yxati (nomi va ikonkasi)
- [x] 2. Ilovaga kunlik limit tanlash: 30, 60 yoki 120 daqiqa
- [x] 3. Ilova bugun qancha ishlatilganini hisoblash
- [ ] 4. Limit tugaganda ilovani to'sish
- [ ] 5. Limitni oshirish faqat ertasi kundan kuchga kirishi
- [ ] 6. To'liq sinov

Hozircha limit va bugungi vaqt faqat ko'rsatiladi, ilovalar hali to'silmaydi.

## Ishga tushirish

1. Loyihani Android Studio'da oching.
2. Emulator yoki telefonni tanlang (Android 7.0 va undan yuqori).
3. **Run** tugmasini bosing.

## Ruxsatlar

**Usage Access**: ilovalar bugun qancha ishlatilganini o'qish uchun. Ilovadagi "Ruxsat berish" tugmasi Sozlamalarni ochadi, ruxsatni o'sha yerda yoqasiz.

Android 11+ da ilovalar ro'yxatini ko'rish uchun manifestda `<queries>` ishlatilgan.
