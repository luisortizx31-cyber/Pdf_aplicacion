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
