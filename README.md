# 📘 README - راهنمای تست Custom Authenticator در Keycloak

## 🎯 هدف

این راهنما مراحل تست **Custom Authenticator** را برای جلوگیری از ورود کاربرانی با دامنه ایمیل مسدودشده (مانند `block.com`) در Keycloak توضیح می‌دهد.

---

## 📋 پیش‌نیازها

- Keycloak (آخرین نسخه) در حال اجرا روی Docker Compose
- فایل JAR پروژه Custom Authenticator در پوشه `providers` مانت یا کپی شده باشد
- Keycloak پس از افزودن JAR ری‌استارت شده باشد

---

## 🛠️ مراحل تست

### ۱. ساخت Realm

یک Realm جدید با نام **`test`** در پنل ادمین Keycloak ایجاد کنید.

### ۲. ساخت کاربر تست (`baduser`)

در Realm `test`، یک کاربر جدید با مشخصات زیر بسازید:

| فیلد | مقدار |
|------|-------|
| **Username** | `baduser` |
| **Email** | `baduser@block.com` |
| **First Name** | `bad` |
| **Last Name** | `user` |
| **Password** | `123456` |

> ⚠️ نکته: مطمئن شوید که ایمیل کاربر **Verify email** نشده یا تنظیمات Realm اجازه ورود با ایمیل تأییدنشده را می‌دهد (یا از طریق `Email verified` را فعال کنید).

### ۳. افزودن Custom Authenticator به Flow

1. از منوی سمت چپ به بخش **Authentication** بروید.
2. یک **Flow** جدید بسازید یا از Flow موجود (مثلاً `Browser`) استفاده کنید.
3. روی گزینه **Add execution** کلیک کنید.
4. از لیست Executionها، **Custom Authenticator** خود را انتخاب و اضافه کنید.
5. مطمئن شوید که Execution به درستی در Flow قرار گرفته و **Requirement** آن روی `REQUIRED` یا `ALTERNATIVE` تنظیم شده است.
6. تنظیمات دامنه مسدودشده (مثلاً `block.com`) را در بخش **Config** همان Execution وارد کنید (در صورت پیاده‌سازی بخش داینامیک).

### ۴. تست ورود کاربر

آدرس زیر را در مرورگر باز کنید:

- http://localhost:8080/realms/test/account


سپس با اطلاعات کاربر `baduser` وارد شوید:

- **Username:** `baduser`
- **Password:** `123456`

---

## ✅ نتیجه مورد انتظار

پس از تلاش برای ورود، باید پیام خطای خوانا مشابه زیر نمایش داده شود:

> ❌ **«دسترسی با این دامنه ایمیل مجاز نیست»**

و کاربر نباید بتواند وارد حساب کاربری خود شود.

---

## 🧪 تست تکمیلی (اختیاری)

برای اطمینان از صحت عملکرد:

1. یک کاربر دیگر با دامنه ایمیل مجاز (مثلاً `gooduser@example.com`) بسازید.
2. با آن کاربر تلاش به ورود کنید.
3. باید بدون مشکل وارد حساب کاربری شود. ✅

---

## 🐞 عیب‌یابی (Troubleshooting)

| مشکل | راه‌حل |
|------|--------|
| Authenticator در لیست Add execution دیده نمی‌شود | بررسی کنید فایل JAR در `providers/` قرار گرفته و Keycloak ری‌استارت شده باشد |
| پیام خطا نمایش داده نمی‌شود | لاگ‌های Keycloak را بررسی کنید (`docker logs keycloak`) و مطمئن شوید Execution در Flow فعال است |
| کاربر مجاز هم مسدود می‌شود | مقدار دامنه مسدودشده در Config Authenticator را بررسی کنید |
| خطای `ClassNotFoundException` | بررسی صحت فایل `META-INF/services/org.keycloak.authentication.AuthenticatorFactory` |

---

## 📝 خلاصه

با طی این مراحل، قابلیت **جلوگیری از ورود بر اساس دامنه ایمیل** به‌صورت کامل تست شده و صحت پیاده‌سازی Custom Authenticator تأیید می‌گردد.

- run

```bash
docker run -p 8080:8080 \
  -e KC_BOOTSTRAP_ADMIN_USERNAME=admin \
  -e KC_BOOTSTRAP_ADMIN_PASSWORD=admin \
  -v /home/falcons/Desktop/keycloak-command/providers:/opt/keycloak/providers \
  quay.io/keycloak/keycloak:latest start-dev
```

---

## 📸 راهنمای تصویری مراحل تست

در ادامه، تصاویر مربوط به هر مرحله از تست Custom Authenticator به همراه توضیحات آن‌ها آورده شده است.

---

### 🖼️ تصویر ۱: ایجاد Realm با نام `test`

**عنوان:** ساخت Realm تست

**توضیح:**
در پنل ادمین Keycloak، از بخش **Manage realms** یک Realm جدید با نام **`test`** ایجاد شده است. پیام سبز رنگ بالای صفحه (`Realm created successfully`) تأیید می‌کند که Realm با موفقیت ساخته شده و هم‌اکنون به‌عنوان `Current realm` انتخاب شده است.

![ایجاد Realm تست](./images/01-create-realm.png)

---

### 🖼️ تصویر ۲: تعریف کاربر `baduser`

**عنوان:** ایجاد کاربر تست با دامنه ایمیل مسدود

**توضیح:**
در بخش **Users** مربوط به Realm `test`، کاربر جدیدی با نام کاربری **`baduser`** و ایمیل **`baduser@block.com`** (با نام و نام خانوادگی `bad` و `user`) در حال ساخت است. هدف این کاربر، تست مسدودسازی دامنه `block.com` توسط Custom Authenticator است.

![تعریف کاربر baduser](./images/02-create-baduser.png)

---

### 🖼️ تصویر ۳: تنظیم رمز عبور کاربر

**عنوان:** تنظیم Credentials کاربر

**توضیح:**
در تب **Credentials** کاربر `baduser`، پنجره **Set password** باز شده و رمز عبور **`123456`** برای او تنظیم می‌شود. گزینه **Temporary** روی `Off` قرار دارد تا کاربر مجبور به تغییر رمز در اولین ورود نباشد.

![تنظیم رمز عبور](./images/03-set-password.png)

---

### 🖼️ تصویر ۴: تأیید ثبت Credentials

**عنوان:** ثبت موفق رمز عبور

**توضیح:**
پس از ذخیره، رمز عبور در لیست Credentials کاربر ثبت شده است (نوع: `Password`، زمان ایجاد: `12/18/2026, 12:21:42 PM`) و پیام موفقیت‌آمیز بودن عملیات نمایش داده می‌شود. همچنین وضعیت کاربر در بالای صفحه روی **Enabled** قرار دارد.

![تأیید ثبت Credentials](./images/04-credentials-saved.png)

---

### 🖼️ تصویر ۵: افزودن Execution سفارشی به Flow

**عنوان:** افزودن Custom Authenticator به Flow

**توضیح:**
در بخش **Authentication** و در جریان (Flow) با نام `baduser - block by email forms`، پنجره **Add execution** باز شده است. از میان Executionهای موجود، گزینه سفارشی **`---Block Specific Email Domain---`** (با توضیح: *Blocks users with a specific email domain*) انتخاب شده تا به Flow اضافه شود.

![افزودن Execution سفارشی](./images/05-add-execution.png)

---

### 🖼️ تصویر ۶: پیکربندی نهایی Flow احراز هویت

**عنوان:** ساختار Flow سفارشی

**توضیح:**
ساختار Flow سفارشی `baduser - block by email forms` نمایش داده شده است. این Flow شامل مراحل زیر است:

- زیرجریان **Browser - Conditional Organization** (به‌صورت Conditional)
- شرط **Condition - user configured**
- مرحله **Organization Identity-First Login**
- زیرجریان **baduser - block by email forms** که خود شامل دو مرحله است:
  1. **Username Password Form** (وضعیت: `Required`)
  2. **`---Block Specific Email Domain---`** (وضعیت: `Disabled` — ⚠️ نکته مهم: برای فعال شدن بررسی دامنه، این گزینه باید روی `Required` یا `Alternative` تنظیم شود).

پیام بالای صفحه (`Flow successfully updated`) نشان‌دهنده ذخیره موفق تغییرات است.

![پیکربندی نهایی Flow](./images/06-flow-configured.png)

---

### 🖼️ تصویر ۷: تلاش برای ورود کاربر `baduser`

**عنوان:** صفحه ورود کاربر

**توضیح:**
کاربر در صفحه **Sign in to your account** (مرتبط با Realm `test`)، نام کاربری **`baduser`** و رمز عبور **`123456`** را وارد کرده و روی دکمه **Sign In** کلیک می‌کند.

![تلاش برای ورود](./images/07-login-attempt.png)

---

### 🖼️ تصویر ۸: نمایش پیام مسدودسازی دامنه

**عنوان:** نتیجه نهایی — جلوگیری از ورود

**توضیح:**
پس از ارسال فرم، Custom Authenticator ورود را مسدود کرده و صفحه خطای زیر نمایش داده می‌شود:

> ❌ **We are sorry...**
> **Login with this email domain is not allowed**

این پیام تأیید می‌کند که مکانیزم جلوگیری از ورود کاربران با دامنه ایمیل مسدودشده (`block.com`) به‌درستی عمل کرده و کاربر اجازه ورود به حساب را پیدا نکرده است.

![نمایش پیام مسدودسازی](./images/08-blocked-message.png)
