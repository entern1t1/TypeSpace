"""Static checks for the local-only about page, avatar and approved icon."""
from pathlib import Path
import hashlib,xml.etree.ElementTree as ET
p=Path(__file__).resolve().parents[1]
s=(p/'app/src/main/java/com/xz1/typespace/AboutPage.java').read_text(encoding='utf8')
m=(p/'app/src/main/AndroidManifest.xml').read_text(encoding='utf8')
asset=p/'app/src/main/res/drawable-nodpi/author_avatar.jpg'
checks=[
 'getPackageInfo(a.getPackageName(),0)' in s,
 'getLongVersionCode()' in s,
 'Intent.ACTION_VIEW' in s,
 'Intent.CATEGORY_BROWSABLE' in s,
 'https://github.com/entern1t1' in s,
 'PROJECT=PROFILE+"/TypeSpace"' in s,
 'PROJECT+"/releases"' in s,
 'PROJECT+"/blob/main/LICENSE"' in s,
 'R.drawable.author_avatar' in s,
 'GPL-3.0' in s,
 'android.permission.INTERNET' in m and 'android:usesCleartextTraffic="false"' in m,
 asset.stat().st_size==3575,
 hashlib.sha256(asset.read_bytes()).hexdigest()=='5944dd159b93449c1caacd733aac383a867113b31dc1f1a99aea18d56ced6389',
 '#FFFFFF' in (p/'app/src/main/res/values/styles.xml').read_text(encoding='utf8'),
 '#2585D7' in next((p/'app/src/main/res/drawable').glob('*mark.xml')).read_text(encoding='utf8'),
]
assert all(checks),[i+1 for i,x in enumerate(checks) if not x]
print(len(checks),'about page / approved launcher source checks passed')
