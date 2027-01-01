from pathlib import Path
p=Path(__file__).resolve().parents[1]
j=p/'app/src/main/java/com/xz1/typespace'
s=(j/'SettingsActivity.java').read_text('utf8')
u=(j/'ReleaseUpdater.java').read_text('utf8')
other={f.name:f.read_text('utf8') for f in j.glob('*.java') if f.name not in {'ReleaseUpdater.java','ReleaseFallback.java'}}
assert 'onResume(){super.onResume();if(prefs!=null)render();ReleaseUpdater.schedule(this,"TypeSpace");}' in s
assert 'ReleaseUpdater.check(this,"TypeSpace",true)' in s
assert all('ReleaseUpdater' not in v for k,v in other.items() if k!='SettingsActivity.java')
assert all('java.net.' not in v and 'HttpURLConnection' not in v and 'openConnection(' not in v for v in other.values())
fallback=(j/'ReleaseFallback.java').read_text('utf8')
assert 'openConnection(' not in fallback and 'HttpURLConnection' not in fallback
assert 'https://api.github.com/repos/entern1t1/' in u and '/releases/latest' in u
assert 'setInstanceFollowRedirects(false)' in u
assert 'a.hasWindowFocus()' in u and 'Intent.ACTION_VIEW' in u
assert 'setConnectTimeout(5000)' in u and 'setReadTimeout(6000)' in u
assert '12L*60*60*1000' in u
assert '256*1024' in u
assert 'REQUEST_INSTALL_PACKAGES' not in (p/'app/src/main/AndroidManifest.xml').read_text('utf8')
assert 'getPrimaryClip' not in u and 'InputConnection' not in u and 'learned_words' not in u
print('13 update-scope and privacy checks passed')
