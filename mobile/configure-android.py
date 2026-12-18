from pathlib import Path
import xml.etree.ElementTree as E
import shutil
ns='http://schemas.android.com/apk/res/android'
E.register_namespace('android',ns)
a=lambda x:'{'+ns+'}'+x
base=Path('android/app/src/main')
p=base/'AndroidManifest.xml'
t=E.parse(p); activity=t.find('./application/activity')
activity.set(a('exported'),'true')
for action in ('VIEW','SEND'):
 f=E.SubElement(activity,'intent-filter')
 E.SubElement(f,'action',{a('name'):'android.intent.action.'+action})
 E.SubElement(f,'category',{a('name'):'android.intent.category.DEFAULT'})
 if action=='VIEW':
  E.SubElement(f,'data',{a('scheme'):'content',a('mimeType'):'application/pdf'})
 else:
  E.SubElement(f,'data',{a('mimeType'):'application/pdf'})
t.write(p,encoding='utf-8',xml_declaration=True)
dest=base/'java/pe/nexora/pdf';dest.mkdir(parents=True,exist_ok=True)
for f in ('MainActivity.java','PdfReceiver.java'):shutil.copyfile(f,dest/f)

# Respect system status/navigation bars on Android 15.
styles=base/'res/values/styles.xml'
tree=E.parse(styles)
for style in tree.getroot().findall('style'):
 if style.get('name')=='AppTheme.NoActionBar':
  E.SubElement(style,'item',{'name':'android:windowOptOutEdgeToEdgeEnforcement'}).text='true'
tree.write(styles,encoding='utf-8',xml_declaration=True)
import os,re
gradle=Path('android/app/build.gradle')
g=gradle.read_text()
v=int(os.environ.get('GITHUB_RUN_NUMBER','1'))
g=re.sub(r'versionCode\s+\d+',f'versionCode {v}',g,count=1)
g=re.sub(r'versionName\s+"[^"]+"',f'versionName "1.{v}"',g,count=1)
gradle.write_text(g)
