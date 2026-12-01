#!/usr/bin/env python3
"""Replace SimpleX branding in UI strings with ТЕНЬ. Idempotent."""
import re, sys, pathlib

ROOT = pathlib.Path(__file__).resolve().parents[2] / "apps/multiplatform/common/src/commonMain/moko-resources"

RU = [
    ("SimpleX ссылка-контакт", "Ссылка-контакт ТЕНИ"),
    ("SimpleX одноразовая ссылка", "Одноразовая ссылка ТЕНИ"),
    ("SimpleX ссылка группы", "Ссылка группы ТЕНИ"),
    ("SimpleX ссылка канала", "Ссылка канала ТЕНИ"),
    ("SimpleX Chat сервис", "Сервис ТЕНИ"),
    ("SimpleX Chat сообщения", "Сообщения ТЕНИ"),
    ("SimpleX Chat звонки", "Звонки ТЕНИ"),
    ("Информация о SimpleX Chat", "О ТЕНИ"),
    ("О SimpleX", "О ТЕНИ"),
    ("SimpleX команда", "Команда ТЕНИ"),
    ("Зачем создан SimpleX", "Зачем создана ТЕНЬ"),
    ("SimpleX логотип", "Логотип ТЕНИ"),
    ("серверы, предоставленные SimpleX Chat", "серверы по умолчанию"),
    ("Безопасность SimpleX Chat", "Безопасность протокола"),
    ("Аудит SimpleX протоколов", "Аудит протоколов"),
    ("через сервер SimpleX Chat", "через сервер"),
    ("SimpleX контактам", "контактам в ТЕНИ"),
    ("SimpleX контакты", "контакты в ТЕНИ"),
    ("с контактами SimpleX", "с контактами"),
    ("SimpleX адресом", "адресом ТЕНИ"),
    ("SimpleX адреса", "адреса ТЕНИ"),
    ("SimpleX адрес", "адрес ТЕНИ"),
    ("SimpleX-ccылкой", "ссылкой ТЕНИ"),
    ("SimpleX-ссылкой", "ссылкой ТЕНИ"),
    ("Адрес релея SimpleX", "Адрес релея"),
    ("Выйти из SimpleX", "Выйти из ТЕНИ"),
    ("из SimpleX Chat", "из ТЕНИ"),
    ("в SimpleX Chat", "в ТЕНИ"),
    ("SimpleX имён", "имён"), ("SimpleX имени", "имени"), ("SimpleX имена", "имена"),
    ("SimpleX имя", "имя"), ("SimpleX доменов", "доменов"), ("SimpleX домен", "домен"),
]
# a noun followed by SimpleX takes the genitive
GENITIVE = re.compile(r"(?i)\b(блокировк[аиуе]|режим блокировки|адрес[аеу]?|командой|краудфандинг|ссылк[аиуе]|ссылок|сет[ьи]|команд[аыуе]|совладельцем|безопасность|аудит)( SimpleX Chat| SimpleX)")

def ru(text):
    for a, b in RU:
        text = text.replace(a, b)
    text = GENITIVE.sub(lambda m: m.group(1) + " ТЕНИ", text)
    return text.replace("SimpleX Chat", "ТЕНЬ").replace("SimpleX", "ТЕНЬ")

def other(text):
    return text.replace("SimpleX Chat", "ТЕНЬ").replace("SimpleX", "ТЕНЬ")

# keep in comments and in technical strings
KEEP = {"core_simplexmq_version"}
# statements about the SimpleX network operators stay true only with the original name
KEEP_PREFIX = ("onboarding_network_operators",)

def process(path, fn):
    out = []
    for line in path.read_text(encoding="utf-8").splitlines(keepends=True):
        m = re.search(r'<string name="([^"]+)"', line)
        if m and m.group(1) not in KEEP and not m.group(1).startswith(KEEP_PREFIX) and "SimpleX" in line:
            line = fn(line)
        out.append(line)
    path.write_text("".join(out), encoding="utf-8")

for d in sorted(ROOT.iterdir()):
    f = d / "strings.xml"
    if f.exists():
        process(f, ru if d.name == "ru" else other)
