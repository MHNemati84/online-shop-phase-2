# فروشگاه آنلاین | فاز دوم اصول طراحی نرم‌افزار

فروشگاه آموزشی خط فرمان با Java 21. مشتری کاتالوگ را مرور می‌کند، سبد و آدرس را مدیریت می‌کند، سفارش می‌دهد و بعد از خرید امتیاز یا نظر ثبت می‌کند. مدیر محصولات، موجودی و سفارش‌ها را مدیریت می‌کند. درگاه پرداخت شبیه‌سازی می‌شود و داده‌ها تا پایان اجرای برنامه در حافظه‌اند.

**عضو گروه** ـ محمدحسین نعمتی | 40212048

**تقسیم کار** ـ تحویل انفرادی، شامل مدل‌سازی، بازطراحی، آزمون و مستندسازی.

**نشانی مخزن** ـ https://github.com/MHNemati84/online-shop-phase-2

| مسیر | محتوا |
|---|---|
| `online-shop/src/main/java` | نقطهٔ ورود، رابط خط فرمان فارسی، سرویس‌ها و مدل دامنه |
| `online-shop/src/test/java` | آزمون‌های پذیرش و رگرسیون |
| `online-shop/dist` | فایل اجرایی JAR |
| `docs/phase2-design.pdf` | مستند طراحی و نمودارهای فاز دوم |
| `docs/diagrams` | منبع قابل ویرایش و PDF نمودارهای UML |
| `docs/class-inventory.tex` | فهرست فیلدها و امضاهای استخراج‌شده از کد فاز دوم |
| `docs/phase2-tests.txt` و `docs/cli-scenario-output.txt` | نتیجهٔ آزمون‌ها و نمونهٔ اجرای نسخهٔ نهایی |
| `report` | مرجع فاز اول و ورودی سناریوی اجرای نمونه |

## اجرا و آزمون

با JDK 21 از پوشهٔ `online-shop` اجرا کنید.

```powershell
java -jar .\dist\online-shop-1.0.0.jar
```

یا در Git Bash، Linux یا macOS با JDK 21 اجرا کنید.

```bash
bash scripts/run-app.sh
bash scripts/run-tests.sh
bash scripts/check-model-sync.sh
bash scripts/build-jar.sh
```

در صورت نصب Maven از `mvn test` یا `mvn clean package` نیز می‌توان استفاده کرد. حساب نمونهٔ مدیر `admin@shop.ir` با رمز `admin123` است. در صورت مشکل راست‌به‌چپ، اجرای فایل JAR در پنجرهٔ جداگانهٔ Git Bash کمک می‌کند.

برای اجرای سناریوی از پیش آماده، از `online-shop` فرمان زیر را در Git Bash اجرا کنید. سناریو شامل ثبت‌نام، ایجاد سفارش، تلاش ناموفق، پرداخت مجدد، ثبت نظر و عملیات مدیر است.

```bash
java -jar dist/online-shop-1.0.0.jar < ../report/cli-scenario-input.txt
```

## ساخت مستند

منابع `dot` را با Graphviz به PDF رندر کنید. برای نمودار توالی از XeLaTeX و بسته‌های `standalone` و `tikz` استفاده شده است. از مسیر `docs`، فایل `phase2-design.tex` را با XeLaTeX و بستهٔ `xepersian` کامپایل کنید. قلم‌های مستند Noto Naskh Arabic، Latin Modern Roman و DejaVu Sans Mono هستند.
