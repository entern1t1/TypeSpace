import pathlib, re, sqlite3, heapq, hashlib
base=pathlib.Path(__file__).resolve().parent
source=base/'dict-src'; out=base/'app/src/main/assets/pinyin.db'
commons={}; chars={}
pat=re.compile(r'^[a-z]+(?: [a-z]+)*$')
for filename,dest in [('8105.dict.yaml',chars),('base.dict.yaml',commons)]:
    for line in (source/filename).read_text(encoding='utf-8').splitlines():
        if line.startswith('#'): continue
        parts=line.split('\t')
        if len(parts)<3: continue
        word,py,weight=parts[:3]
        py=py.strip().lower().replace('ü','v')
        if not word or len(word)>12 or not pat.fullmatch(py):continue
        try: weight=max(1,int(float(weight)))
        except ValueError:continue
        syllables=py.split(); key=''.join(syllables);abbr=''.join(p[0] for p in syllables)
        if len(key)>48:continue
        row=(key,abbr,word,weight,len(syllables))
        old=dest.get((key,word))
        if old is None or weight>old[3]:dest[(key,word)]=row
# Frequent compact terms plus all character readings; leave rare terms to composition.
selected={k:v for k,v in chars.items()}
for row in heapq.nlargest(90000,commons.values(),key=lambda r:r[3]): selected[(row[0],row[2])]=row
# Add private-app names as ordinary original vocabulary, not personal data.
for word,py,wt in [('页间','ye jian',10000),('曲间','qu jian',10000),('清间','qing jian',10000),('字间','zi jian',10000)]:
    parts=py.split(); key=''.join(parts);selected[(key,word)]=(key,''.join(x[0] for x in parts),word,wt,len(parts))
if out.exists():out.unlink()
db=sqlite3.connect(out);db.execute('PRAGMA page_size=4096');db.execute('PRAGMA journal_mode=OFF');db.execute('PRAGMA synchronous=OFF');db.execute('CREATE TABLE lex(k TEXT NOT NULL,a TEXT NOT NULL,w TEXT NOT NULL,n INTEGER NOT NULL,s INTEGER NOT NULL)');db.executemany('INSERT INTO lex VALUES(?,?,?,?,?)',sorted(selected.values(),key=lambda r:(r[0],-r[3],r[2])));db.executescript('CREATE INDEX idx_key ON lex(k,n DESC); CREATE INDEX idx_abbr ON lex(a,n DESC); CREATE INDEX idx_word ON lex(w); VACUUM; PRAGMA user_version=1;');db.commit();print('Dictionary entries:',db.execute('SELECT count(*) FROM lex').fetchone()[0]);print('DB size:',out.stat().st_size);print('Examples:',db.execute("SELECT w FROM lex WHERE k='nihao' ORDER BY n DESC LIMIT 4").fetchall());db.close()
