import json
import getpass
import hashlib
import secrets
import sys
import re
from pathlib import Path
from datetime import datetime

PIN_FILE = Path("pin.json")
FILE = Path("reports.json")

APP = "حاجي پتنګ"
CREATOR = "مجتبي امینی"
VERSION = "1.0"
CHANNEL = "https://whatsapp.com/channel/0029Vb9y2ekHltY8v0ah1s10"

GREEN = "\033[92m"
CYAN = "\033[96m"
YELLOW = "\033[93m"
RED = "\033[91m"
WHITE = "\033[97m"
MAGENTA = "\033[95m"
RESET = "\033[0m"

def verify_pin():
    if not PIN_FILE.exists():
        print("\nد حاجي پتنګ نوی PIN جوړ کړه.")
        while True:
            pin = getpass.getpass("نوی PIN (لږ تر لږه 4 شمېرې): ")
            if not pin.isdigit() or len(pin) < 4:
                print("PIN باید لږ تر لږه 4 شمېرې وي.")
                continue
            confirm = getpass.getpass("PIN بیا ولیکه: ")
            if pin != confirm:
                print("PIN برابر نه دی.")
                continue
            salt = secrets.token_bytes(16)
            digest = hashlib.scrypt(pin.encode(), salt=salt, n=16384, r=8, p=1)
            PIN_FILE.write_text(salt.hex() + "\n" + digest.hex(), encoding="utf-8")
            print(GREEN + "PIN په بریالیتوب جوړ شو." + RESET)
            return

    try:
        salt_hex, digest_hex = PIN_FILE.read_text(encoding="utf-8").splitlines()
        salt = bytes.fromhex(salt_hex)
        expected = bytes.fromhex(digest_hex)
    except (ValueError, OSError):
        print(RED + "د PIN فایل ستونزه لري. له ملاتړ سره اړیکه ونیسه." + RESET)
        sys.exit(1)

    for _ in range(3):
        pin = getpass.getpass("د حاجي پتنګ PIN ولیکه: ")
        actual = hashlib.scrypt(pin.encode(), salt=salt, n=16384, r=8, p=1)
        if secrets.compare_digest(actual, expected):
            print(GREEN + "\nPIN سم دی. ښه راغلاست!" + RESET)
            return
        print(RED + "PIN ناسم دی." + RESET)

    print(RED + "درې ځله ناسم PIN. پروګرام بند شو." + RESET)
    sys.exit(1)

def load():
    if not FILE.exists():
        return []
    try:
        data = json.loads(FILE.read_text(encoding="utf-8"))
        return data if isinstance(data, list) else []
    except (json.JSONDecodeError, OSError):
        print(RED + "د راپورونو فایل لوستل کېدای نه شي." + RESET)
        return []

def save(data):
    FILE.write_text(
        json.dumps(data, ensure_ascii=False, indent=2),
        encoding="utf-8"
    )

def country(number):
    n = re.sub(r'[\s()-]', '', number)
    if not n.startswith('+') or not n[1:].isdigit():
        return 'د نمبر بڼه ناسمه ده'
    countries = {
        '+93': '🇦🇫 افغانستان', '+98': '🇮🇷 ایران',
        '+92': '🇵🇰 پاکستان', '+91': '🇮🇳 هند',
        '+1': '🇺🇸 امریکا / 🇨🇦 کاناډا',
        '+44': '🇬🇧 برېتانیا', '+49': '🇩🇪 جرمني',
        '+31': '🇳🇱 هالنډ', '+33': '🇫🇷 فرانسه',
        '+39': '🇮🇹 ایټالیا', '+90': '🇹🇷 ترکیه',
        '+971': '🇦🇪 متحده عربي امارات',
        '+966': '🇸🇦 سعودي عربستان',
        '+974': '🇶🇦 قطر', '+61': '🇦🇺 اسټرالیا',
        '+7': '🇷🇺 روسیه / 🇰🇿 قزاقستان'
    }
    for code in sorted(countries, key=len, reverse=True):
        if n.startswith(code):
            return countries[code]
    return '🌍 هېواد ونه پېژندل شو'

def show_reports():
    reports = load()
    print(CYAN + f"\nټول ثبت شوي راپورونه: {len(reports)}" + RESET)
    if not reports:
        print(YELLOW + "تر اوسه راپور نشته." + RESET)
        return
    for i, r in enumerate(reports, 1):
        n = str(r.get("number", "نامعلوم"))
        masked = n[:3] + "*" * max(0, len(n)-5) + n[-2:] if len(n) > 5 else "*" * len(n)
        print(CYAN + f"\n{i}. نمبر: {masked}" + RESET)
        print("موضوع:", r.get("reason", "نامعلوم"))
        print("نېټه:", r.get("date", "نامعلوم"))
        print("حالت:", r.get("status", "ثبت شوی"))

def header():
    print("[2J[H", end="")
    print(MAGENTA + "╔" + "═"*40 + "╗" + RESET)
    print(GREEN + "║          🛡️ حاجي پتنګ          ║" + RESET)
    print(CYAN + "║       WHATSAPP PROTECTOR        ║" + RESET)
    print(MAGENTA + "╠" + "═"*40 + "╣" + RESET)
    print(WHITE + f" جوړوونکی: {CREATOR}" + RESET)
    print(YELLOW + f" نسخه: {VERSION}" + RESET)
    print(GREEN + "║     خوندي او اسانه راپورونه      ║" + RESET)
    print(MAGENTA + "╚" + "═"*40 + "╝" + RESET)

verify_pin()

while True:
    header()
    print(GREEN + "\n  1." + WHITE + " د نمبر هېواد پېژندل")
    print(CYAN + "  2. 📝 د ځورونې راپور ثبتول" + RESET)
    print(YELLOW + "  3. 📋 ثبت شوي راپورونه او شمېر" + RESET)
    print(RED + "  4. 🗑️ د راپور حذفول" + RESET)
    print(CYAN + "  5. 🛡️ د WhatsApp رسمي شکایت" + RESET)
    print(MAGENTA + "  6. 📢 زموږ چینل" + RESET)
    print(RED + "  0. 🚪 وتل" + RESET)
    print(MAGENTA + "╰──────────────────────────╯" + RESET)
    print(CYAN + "\n" + "─" * 40 + RESET)

    choice = input(YELLOW + "  خپل انتخاب ولیکه: " + RESET).strip()

    if choice == "1":
        number = input("نمبر (+93 یا +98): ").strip()
        print(CYAN + country(number) + RESET)

    elif choice == "2":
        number = input("د راپور نمبر: ").strip()
        reason = input("د ځورونې موضوع: ").strip()
        if number and reason:
            reports = load()
            reports.append({
                "number": number,
                "reason": reason,
                "date": datetime.now().isoformat(timespec="minutes"),
                "status": "ثبت شوی"
            })
            save(reports)
            print(GREEN + "✅ راپور په موبایل کې ثبت شو." + RESET)
            print(YELLOW + "یادونه: دا یوازې محلي ثبت دی، WhatsApp ته نه لېږل کېږي." + RESET)
        else:
            print(RED + "معلومات بشپړ نه دي." + RESET)

    elif choice == "3":
        show_reports()

    elif choice == "4":
        show_reports()
        reports = load()
        if reports:
            answer = input("\nد حذف لپاره د راپور شمېره ولیکه: ").strip()
            if answer.isdigit() and 1 <= int(answer) <= len(reports):
                confirm = input("ایا ډاډه یې؟ (هو/نه): ").strip()
                if confirm == "هو":
                    removed = reports.pop(int(answer) - 1)
                    save(reports)
                    print(GREEN + "راپور له موبایل څخه حذف شو." + RESET)
                else:
                    print(YELLOW + "حذف لغوه شو." + RESET)
            else:
                print(RED + "ناسمه شمېره." + RESET)

    elif choice == "5":
        print(CYAN + "\nد WhatsApp رسمي شکایت:" + RESET)
        print("۱. د اړوند کس چټ خلاص کړه.")
        print("۲. د پروفایل معلوماتو ته لاړ شه.")
        print("۳. د Report انتخاب وکاروه.")
        print("۴. یوازې د رښتینې سرغړونې په اړه شکایت وکړه.")
        print(YELLOW + "دا پروګرام په خپله راپور نه لېږي او حساب نه بندوي." + RESET)

    elif choice == "6":
        print(CYAN + "\n📢 کانال فکري خپرويه اداره🎉💫" + RESET)
        print(GREEN + CHANNEL + RESET)

    elif choice == "0":
        print(GREEN + "\nپه خیر! د حاجي پتنګ له کارولو مننه. ❤️" + RESET)
        break

    else:
        print(RED + "ناسم انتخاب!" + RESET)

    input(YELLOW + "\nبېرته مینو ته د تګ لپاره Enter ورکړه..." + RESET)
