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