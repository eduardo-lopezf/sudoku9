"""Comprueba que todos los textos de la app estén traducidos en assets/en.txt, con los mismos huecos, y que no sobre ninguno."""
import glob, os, re, sys
os.chdir(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
lines = [l.rstrip("\n") for l in open("assets/en.txt", encoding="utf-8") if l.strip() and not l.startswith("#")]
en = dict(zip(lines[::2], lines[1::2]))
bad = [f"Repetido: {k}" for k in set(lines[::2]) if lines[::2].count(k) > 1]
if len(lines) % 2: bad.append("Falta una línea: textos y traducciones van por parejas")
# Mensajes de fallos internos y nombres que no se traducen.
SKIP = re.compile(r"Sudoku Nueve(\\t.*| | · )?|Sudoku sin solución|Demasiado grande|Texto repetido: |Sin traducir: |Pareja|Trío|Cuarteto|Mukyū|Kyū|Shodan|Nidan|Sandan|Yondan|Godan|Rokudan|Nanadan|Hachidan|Kudan|Jūdan|Jūichidan|Jūnidan|Jūsandan|Jūyondan|Jūgodan|ViewConstructor|\n?fin\n?")
STR = r'"(?:[^"\\]|\\.)*"'
used = set()
for f in glob.glob("src/**/*.java", recursive=True):
    src = open(f, encoding="utf-8").read()
    src = re.sub(rf"({STR})|//[^\n]*|/\*.*?\*/", lambda m: m[1] or "", src, flags=re.S)
    # Une los literales partidos en varias líneas.
    src = re.sub(r'(?<!\\)"\s*\+\s*"', "", src)
    for m in re.finditer(STR, src):
        s = m[0][1:-1]
        s_ = s.replace("\\t", " ")
        if s in en: used.add(s); continue
        translated = f.endswith("YearMonth.java") or re.search(r"(?<![\w.])t\((?:[^\"();]*\?\s*)?$", src[:m.start()])
        # Texto para personas: empieza por mayúscula, lleva tildes o tiene varias palabras.
        human = re.search(r"[^\W\d_]{2}", s_) and (re.match(r"[¿¡A-ZÁÉÍÓÚ][a-záéíóú]", s) or re.search(r"[áéíóúñ¿¡«]|[^\W\d_]{2,} [^\W\d_]", s_))
        if (translated or human) and not SKIP.fullmatch(s): bad.append(f"Sin traducir en {os.path.basename(f)}: {s}")
for k in en:
    if k not in used: bad.append(f"Sobra: {k}")
    if sorted(set(re.findall(r"\{\d\}", k))) != sorted(set(re.findall(r"\{\d\}", en[k]))): bad.append(f"Huecos distintos: {k}")
print("\n".join(bad) if "-v" in sys.argv or len(bad) < 40 else f"{len(bad)} fallos; usa -v para verlos")
print(f"{len(en)} textos, {len(used)} en uso, {len(bad)} fallos")
sys.exit(bool(bad))
