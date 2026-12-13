"""Contrôle d'intégration facultatif avec openpyxl et un paquet ODF 1.2 minimal."""
from datetime import date
from pathlib import Path
from zipfile import ZipFile
from openpyxl import Workbook

Path("build").mkdir(exist_ok=True)
wb = Workbook()
for index in range(2):
    page = wb.active if not index else wb.create_sheet()
    page.append(["Carte fictive"])
    page.append(["Date d'achat", "Libellé", "Montant (€)"])
    page.append([date(2026, 11, 12 + index), "Grand Frais", -80.25])
wb.save("build/card.xlsx")
mime = "application/vnd.oasis.opendocument.spreadsheet"
with ZipFile("build/account.ods", "w") as out:
    out.writestr("mimetype", mime)
    out.writestr("META-INF/manifest.xml", f"""<manifest:manifest xmlns:manifest="urn:oasis:names:tc:opendocument:xmlns:manifest:1.0" manifest:version="1.2">
    <manifest:file-entry manifest:full-path="/" manifest:media-type="{mime}"/>
    <manifest:file-entry manifest:full-path="content.xml" manifest:media-type="text/xml"/>
    </manifest:manifest>""")
    out.writestr("content.xml", """<office:document-content xmlns:office="urn:oasis:names:tc:opendocument:xmlns:office:1.0"
    xmlns:table="urn:oasis:names:tc:opendocument:xmlns:table:1.0" xmlns:text="urn:oasis:names:tc:opendocument:xmlns:text:1.0" office:version="1.2">
    <office:body><office:spreadsheet><table:table table:name="Compte">
    <table:table-row>""" + "".join(f'<table:table-cell office:value-type="string"><text:p>{title}</text:p></table:table-cell>' for title in ["Date","Libellé","Débit","Crédit"]) + """
    </table:table-row><table:table-row>
    <table:table-cell office:value-type="date" office:date-value="2026-11-30"><text:p>30/11/2026</text:p></table:table-cell>
    <table:table-cell office:value-type="string"><text:p>Relevé carte</text:p></table:table-cell>
    <table:table-cell office:value-type="float" office:value="160.50"><text:p>160,50</text:p></table:table-cell>
    <table:table-cell/>
    </table:table-row></table:table></office:spreadsheet></office:body></office:document-content>""")
