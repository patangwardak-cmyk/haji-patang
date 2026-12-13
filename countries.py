import re

def check_number(number):
    clean = re.sub(r'[\s()-]', '', number)

    if clean.startswith("00"):
        clean = "+" + clean[2:]
    elif not clean.startswith("+"):
        clean = "+" + clean

    if not clean[1:].isdigit():
        return "❌ د نمبر بڼه ناسمه ده."

    if clean.startswith("+93"):
        return "🇦🇫 افغانستان"
    elif clean.startswith("+98"):
        return "🇮🇷 ایران"
    else:
        return "🌍 بل هېواد"

if __name__ == "__main__":
    number = input("د موبایل نمبر ولیکئ: ")
    print("پېژندنه:", check_number(number))
    print("یادونه: دا یوازې د هېواد کوډ پېژني، فعالوالی نه تاییدوي.")
