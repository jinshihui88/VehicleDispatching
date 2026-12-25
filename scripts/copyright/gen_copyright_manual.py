# -*- coding: utf-8 -*-
"""
把《软件说明书》Markdown 稿排版为软著「文档鉴别材料」DOCX。

- A4 纵向；页眉：无人车智能调度平台 V1.0    软件说明书；页脚：第 X 页  共 NUMPAGES 页
- 第 1–10 章：正文宋体/小四 12pt，固定行距 19pt，首行缩进 2 字符
- 第 11 章：系统界面截图，按「左图右文」卡片排版，每页 2–3 幅截图，说明文字 9.5pt/13pt
- 插图与说明来自同目录 页面截图说明.json，截图取自 软著材料/截图_jpg

用法：
    python gen_copyright_manual.py
"""
import json
from pathlib import Path

from docx import Document
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_LINE_SPACING
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Pt, RGBColor

SOFT_NAME = "无人车智能调度平台"
SOFT_VER = "V1.0"
DOC_TITLE = "软件说明书"
REPO = Path(r"D:/project/VehicleDispatching")
OUT_DIR = REPO / "软著材料"
SRC_MD = OUT_DIR / f"{DOC_TITLE}-{SOFT_NAME}{SOFT_VER}.md"
SHOT_JSON = OUT_DIR / "页面截图说明.json"
SHOT_DIR = OUT_DIR / "截图_jpg"
OUT_DOCX = OUT_DIR / f"{DOC_TITLE}-{SOFT_NAME}{SOFT_VER}.docx"

BODY_PT = 12
BODY_FONT = "宋体"
HEAD_FONT = "黑体"
LATIN_FONT = "Times New Roman"
LINE_PT = 19
CARD_PT = 9.5
CARD_LINE_PT = 13

TBLPR_ORDER = ['tblStyle', 'tblpPr', 'tblOverlap', 'bidiVisual', 'tblStyleRowBandSize',
               'tblStyleColBandSize', 'tblW', 'jc', 'tblCellSpacing', 'tblInd', 'tblBorders',
               'shd', 'tblLayout', 'tblCellMar', 'tblLook', 'tblCaption', 'tblDescription']


def set_run(run, east=BODY_FONT, latin=LATIN_FONT, size=BODY_PT, bold=False, color=None):
    run.font.name = latin
    run.font.size = Pt(size)
    run.bold = bold
    if color is not None:
        run.font.color.rgb = RGBColor(*color)
    rPr = run._element.get_or_add_rPr()
    rFonts = rPr.get_or_add_rFonts()
    rFonts.set(qn("w:ascii"), latin)
    rFonts.set(qn("w:hAnsi"), latin)
    rFonts.set(qn("w:eastAsia"), east)


def add_field(paragraph, instr: str):
    run = paragraph.add_run()
    b = OxmlElement("w:fldChar")
    b.set(qn("w:fldCharType"), "begin")
    b.set(qn("w:dirty"), "true")
    i = OxmlElement("w:instrText")
    i.set(qn("xml:space"), "preserve")
    i.text = f" {instr} "
    s = OxmlElement("w:fldChar")
    s.set(qn("w:fldCharType"), "separate")
    t = OxmlElement("w:t")
    t.text = "1"
    e = OxmlElement("w:fldChar")
    e.set(qn("w:fldCharType"), "end")
    for el in (b, i, s, t, e):
        run._r.append(el)
    set_run(run, east="宋体", latin="Times New Roman", size=9)
    return run


def add_paragraph_border(paragraph, side: str = "bottom"):
    pPr = paragraph._p.get_or_add_pPr()
    pBdr = OxmlElement("w:pBdr")
    el = OxmlElement(f"w:{side}")
    el.set(qn("w:val"), "single")
    el.set(qn("w:sz"), "4")
    el.set(qn("w:space"), "1")
    el.set(qn("w:color"), "808080")
    pBdr.append(el)
    pPr.append(pBdr)


def insert_tblpr_child(tblPr, el):
    tag = el.tag.split('}')[-1]
    idx = TBLPR_ORDER.index(tag)
    for child in list(tblPr):
        ctag = child.tag.split('}')[-1]
        if ctag in TBLPR_ORDER and TBLPR_ORDER.index(ctag) > idx:
            child.addprevious(el)
            return
    tblPr.append(el)


def build_page_setup(doc):
    sec = doc.sections[0]
    sec.page_width, sec.page_height = Cm(21), Cm(29.7)
    sec.top_margin, sec.bottom_margin = Cm(2.2), Cm(1.8)
    sec.left_margin, sec.right_margin = Cm(2.0), Cm(2.0)
    sec.header_distance, sec.footer_distance = Cm(1.1), Cm(0.9)

    hp = sec.header.paragraphs[0]
    hp.alignment = WD_ALIGN_PARAGRAPH.CENTER
    hp.paragraph_format.space_before = Pt(0)
    hp.paragraph_format.space_after = Pt(0)
    hp.paragraph_format.line_spacing = Pt(12)
    set_run(hp.add_run(f"{SOFT_NAME} {SOFT_VER}    {DOC_TITLE}"), east="宋体", latin="Times New Roman", size=9)
    add_paragraph_border(hp, "bottom")

    fp = sec.footer.paragraphs[0]
    fp.alignment = WD_ALIGN_PARAGRAPH.CENTER
    fp.paragraph_format.space_before = Pt(0)
    fp.paragraph_format.space_after = Pt(0)
    fp.paragraph_format.line_spacing = Pt(12)
    add_paragraph_border(fp, "top")
    set_run(fp.add_run("第 "), east="宋体", latin="Times New Roman", size=9)
    add_field(fp, "PAGE")
    set_run(fp.add_run(" 页  共 "), east="宋体", latin="Times New Roman", size=9)
    add_field(fp, "NUMPAGES")
    set_run(fp.add_run(" 页"), east="宋体", latin="Times New Roman", size=9)


def add_title_block(doc):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    pf = p.paragraph_format
    pf.space_before = Pt(0)
    pf.space_after = Pt(0)
    pf.line_spacing = Pt(28)
    pf.line_spacing_rule = WD_LINE_SPACING.EXACTLY
    set_run(p.add_run(f"{SOFT_NAME} {SOFT_VER}"), east=HEAD_FONT, latin="Arial", size=16, bold=True)

    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    pf = p.paragraph_format
    pf.space_before = Pt(0)
    pf.space_after = Pt(0)
    pf.line_spacing = Pt(24)
    pf.line_spacing_rule = WD_LINE_SPACING.EXACTLY
    set_run(p.add_run(DOC_TITLE), east=HEAD_FONT, latin="Arial", size=14, bold=True)

    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    pf = p.paragraph_format
    pf.space_before = Pt(0)
    pf.space_after = Pt(4)
    pf.line_spacing = Pt(18)
    pf.line_spacing_rule = WD_LINE_SPACING.EXACTLY
    set_run(p.add_run("文档版本：V1.0        编制日期：2026 年 12 月        适用软件版本：V1.0"),
            east="宋体", latin="Times New Roman", size=9)
    add_paragraph_border(p, "bottom")


def parse_md(text: str):
    items = []
    for raw in text.splitlines():
        line = raw.strip()
        if not line:
            continue
        if line.startswith("### "):
            items.append(("h2", line[4:].strip()))
        elif line.startswith("## "):
            items.append(("h1", line[3:].strip()))
        elif line.startswith("# "):
            items.append(("h1", line[2:].strip()))
        else:
            items.append(("p", line))
    return items


def add_body_paragraph(doc, text, size=BODY_PT, line_pt=LINE_PT, bold=False,
                       east=BODY_FONT, latin=LATIN_FONT, indent=True,
                       align=WD_ALIGN_PARAGRAPH.JUSTIFY, before=0, after=0,
                       page_break=False, keep_next=False):
    p = doc.add_paragraph()
    pf = p.paragraph_format
    pf.space_before = Pt(before)
    pf.space_after = Pt(after)
    pf.line_spacing = Pt(line_pt)
    pf.line_spacing_rule = WD_LINE_SPACING.EXACTLY
    pf.alignment = align
    pf.keep_with_next = keep_next
    if page_break:
        pf.page_break_before = True
    if indent:
        pf.first_line_indent = Pt(size * 2)
    set_run(p.add_run(text), east=east, latin=latin, size=size, bold=bold)
    return p


def setup_card_table(table, widths_cm, border_color="C8C8C8"):
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    table.autofit = False
    tblPr = table._tbl.tblPr
    borders = OxmlElement("w:tblBorders")
    for edge in ("top", "left", "bottom", "right", "insideH", "insideV"):
        el = OxmlElement(f"w:{edge}")
        el.set(qn("w:val"), "single")
        el.set(qn("w:sz"), "4")
        el.set(qn("w:space"), "0")
        el.set(qn("w:color"), border_color)
        borders.append(el)
    insert_tblpr_child(tblPr, borders)
    layout = OxmlElement("w:tblLayout")
    layout.set(qn("w:type"), "fixed")
    insert_tblpr_child(tblPr, layout)
    mar = OxmlElement("w:tblCellMar")
    for name, val in (("top", 70), ("left", 90), ("bottom", 70), ("right", 90)):
        e = OxmlElement(f"w:{name}")
        e.set(qn("w:w"), str(val))
        e.set(qn("w:type"), "dxa")
        mar.append(e)
    insert_tblpr_child(tblPr, mar)
    for idx, w in enumerate(widths_cm):
        table.columns[idx].width = Cm(w)
    for row in table.rows:
        trPr = row._tr.get_or_add_trPr()
        trPr.append(OxmlElement("w:cantSplit"))
        for idx, w in enumerate(widths_cm):
            row.cells[idx].width = Cm(w)


def add_image_cell(cell, img_path: Path, caption: str, img_w_cm: float):
    p = cell.paragraphs[0]
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    pf = p.paragraph_format
    pf.space_before = Pt(2)
    pf.space_after = Pt(2)
    pf.line_spacing = 1.0
    p.add_run().add_picture(str(img_path), width=Cm(img_w_cm))
    cp = cell.add_paragraph()
    cp.alignment = WD_ALIGN_PARAGRAPH.CENTER
    cpf = cp.paragraph_format
    cpf.space_before = Pt(0)
    cpf.space_after = Pt(0)
    cpf.line_spacing = Pt(CARD_LINE_PT)
    cpf.line_spacing_rule = WD_LINE_SPACING.EXACTLY
    set_run(cp.add_run(caption), east="宋体", latin="Times New Roman", size=9)


def add_text_cell(cell, entry: dict, desc_pt=CARD_PT, line_pt=CARD_LINE_PT, append=False):
    p = cell.add_paragraph() if append else cell.paragraphs[0]
    pf = p.paragraph_format
    pf.space_before = Pt(0)
    pf.space_after = Pt(0)
    pf.line_spacing = Pt(line_pt)
    pf.line_spacing_rule = WD_LINE_SPACING.EXACTLY
    pf.alignment = WD_ALIGN_PARAGRAPH.LEFT
    set_run(p.add_run(f"页面路径：{entry['path']}"), east="宋体", latin="Times New Roman",
            size=9, color=(0x59, 0x59, 0x59))
    for para in entry['desc'] if isinstance(entry['desc'], list) else [entry['desc']]:
        dp = cell.add_paragraph()
        dpf = dp.paragraph_format
        dpf.space_before = Pt(0)
        dpf.space_after = Pt(0)
        dpf.line_spacing = Pt(line_pt)
        dpf.line_spacing_rule = WD_LINE_SPACING.EXACTLY
        dpf.first_line_indent = Pt(desc_pt * 2)
        dpf.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
        set_run(dp.add_run(para), east="宋体", latin="Times New Roman", size=desc_pt)


def add_page_break_spacer(doc):
    sp = doc.add_paragraph()
    spf = sp.paragraph_format
    spf.space_before = Pt(0)
    spf.space_after = Pt(0)
    spf.line_spacing = Pt(1)
    spf.line_spacing_rule = WD_LINE_SPACING.EXACTLY
    spf.page_break_before = True
    sp.add_run(" ")


def add_card_page(doc, entries, fig_no: dict, layout: str, heading: str = None,
                  heading_page_break: bool = False):
    """一页展示 2–3 张卡片（左图右文）；layout: standard(3 张) / wide(2 张)"""
    if heading:
        add_body_paragraph(doc, heading, size=12, line_pt=18, bold=True, east=HEAD_FONT,
                           latin="Arial", indent=False, align=WD_ALIGN_PARAGRAPH.LEFT,
                           before=0, after=2, page_break=heading_page_break, keep_next=True)
    else:
        add_page_break_spacer(doc)

    if layout == "wide":
        widths = [10.4, 6.6]
        img_w = 9.8
    else:
        widths = [8.5, 8.5]
        img_w = 7.9

    table = doc.add_table(rows=len(entries), cols=2)
    setup_card_table(table, widths)
    for i, entry in enumerate(entries):
        row = table.rows[i]
        img = SHOT_DIR / (entry['file'] + '.jpg')
        if not img.exists():
            raise FileNotFoundError(img)
        cap = f"图 11-{fig_no[entry['file']]}  {entry['title']}"
        add_image_cell(row.cells[0], img, cap, img_w)
        add_text_cell(row.cells[1], entry)


def add_mobile_page(doc, entries, fig_no: dict):
    add_page_break_spacer(doc)
    table = doc.add_table(rows=1, cols=3)
    setup_card_table(table, [5.67, 5.67, 5.66])
    for idx, entry in enumerate(entries):
        cell = table.rows[0].cells[idx]
        add_image_cell(cell, SHOT_DIR / (entry['file'] + '.jpg'),
                       f"图 11-{fig_no[entry['file']]}  {entry['title']}", 4.0)
        add_text_cell(cell, entry, append=True)


def add_chapter11(doc):
    data = json.loads(SHOT_JSON.read_text(encoding='utf-8'))
    by_file = {e['file']: e for e in data}

    desktop_sections = [
        ("11.2 调度运营页面",
         [['05-workbench', '06-dashboard', '07-analytics'],
          ['08-analytics-charging', '09-analytics-custom-report', '10-analytics-report-history'],
          ['11-orders', '12-order-detail', '13-tasks'],
          ['14-task-detail', '15-vehicles', '16-vehicle-tracking'],
          ['17-park-overview', '18-vehicle-detail', '19-exceptions']]),
        ("11.3 基础设施与运营配置页面",
         [['20-infra-parks', '21-infra-stations', '22-infra-parking-slots'],
          ['23-infra-charging-piles', '24-infra-swap-cabinets', '25-infra-road-network'],
          ['34-infra-traffic', '35-infra-geofences', '36-digital-twin'],
          ['37-vertical-routes', '38-vertical-hub', '39-vertical-peak-mode'],
          ['40-vertical-automation-rules', '41-vertical-ops-snapshot']]),
        ("11.4 系统管理页面",
         [['26-system-users', '27-system-operate-logs', '28-system-alert-settings'],
          ['29-system-dispatch-strategy', '30-system-report-schedule', '31-system-security'],
          ['32-field-ops-tickets', '33-system-integration', '42-system-config-check'],
          ['43-system-health', '44-profile']]),
    ]

    order = ['01-login', '02-mobile-order', '03-mobile-orders', '04-mobile-profile']
    for _, pages in desktop_sections:
        for page in pages:
            order.extend(page)
    fig_no = {f: i + 1 for i, f in enumerate(order)}
    assert len(fig_no) == 44, len(fig_no)

    add_body_paragraph(doc, "11、系统界面截图", size=13, line_pt=24, bold=True, east=HEAD_FONT,
                       latin="Arial", indent=False, align=WD_ALIGN_PARAGRAPH.LEFT,
                       before=8, after=2, page_break=True, keep_next=True)
    add_body_paragraph(
        doc,
        "本章按功能模块顺序给出系统全部前台页面的实际运行截图，共 44 幅，与第 5 章操作说明配合阅读。"
        "截图取自本地运行环境，其中桌面端页面视口为 1440×900，移动端页面视口为 390×844；"
        "每幅截图下方标注页面路径并配以界面说明，便于审查人员对照了解软件的实际界面与交互能力。",
        size=BODY_PT, line_pt=LINE_PT, indent=True, after=2, keep_next=True)

    add_body_paragraph(doc, "11.1 登录与移动端页面", size=12, line_pt=18, bold=True,
                       east=HEAD_FONT, latin="Arial", indent=False,
                       align=WD_ALIGN_PARAGRAPH.LEFT, before=0, after=2, keep_next=True)
    login_entry = by_file['01-login']
    table = doc.add_table(rows=1, cols=2)
    setup_card_table(table, [10.4, 6.6])
    add_image_cell(table.rows[0].cells[0], SHOT_DIR / '01-login.jpg',
                   f"图 11-{fig_no['01-login']}  {login_entry['title']}", 9.8)
    add_text_cell(table.rows[0].cells[1], login_entry)

    add_body_paragraph(doc, "登录成功后系统按角色加载导航菜单与页面权限，各角色的主要权限范围如下：",
                       size=12, line_pt=LINE_PT, indent=False, align=WD_ALIGN_PARAGRAPH.LEFT,
                       before=4, after=0)
    role_notes = [
        "管理员（ADMIN）：可使用监控台、处置台与分析台全部业务功能，并维护用户、调度策略、基础设施、告警设置与外部集成等配置项。",
        "调度员（OPERATOR）：可使用调度工作台、订单管理、调度任务、车辆管理、异常处置与运营分析等功能，执行日常派车与调度操作。",
        "观察员（VIEWER）：以查看监控大屏、订单、任务、车辆与运营分析数据为主，不执行派车、改派、取消与配置修改等写操作。",
        "现场运维（FIELD_OPS）：登录后默认进入现场工单页面，仅可处理现场工单与维护个人设置，用于异常现场处置的闭环协同。",
    ]
    for note in role_notes:
        add_body_paragraph(doc, "· " + note, size=12, line_pt=LINE_PT, indent=False,
                           align=WD_ALIGN_PARAGRAPH.LEFT, before=0, after=0)

    add_mobile_page(doc, [by_file['02-mobile-order'], by_file['03-mobile-orders'],
                          by_file['04-mobile-profile']], fig_no)

    for sec_title, pages in desktop_sections:
        for pi, page in enumerate(pages):
            entries = [by_file[f] for f in page]
            layout = "standard" if len(entries) == 3 else "wide"
            add_card_page(doc, entries, fig_no, layout,
                          heading=sec_title if pi == 0 else None,
                          heading_page_break=True)


def main():
    if not SRC_MD.exists():
        raise SystemExit(f"找不到说明书稿：{SRC_MD}")
    items = parse_md(SRC_MD.read_text(encoding="utf-8"))
    doc = Document()
    style = doc.styles["Normal"]
    style.font.name = LATIN_FONT
    style.font.size = Pt(BODY_PT)
    style.paragraph_format.space_before = Pt(0)
    style.paragraph_format.space_after = Pt(0)
    style.paragraph_format.line_spacing = Pt(LINE_PT)
    style.paragraph_format.line_spacing_rule = WD_LINE_SPACING.EXACTLY
    build_page_setup(doc)
    add_title_block(doc)

    for kind, text in items:
        p = doc.add_paragraph()
        pf = p.paragraph_format
        pf.space_before = Pt(0)
        pf.space_after = Pt(0)
        if kind == "h1":
            pf.line_spacing = Pt(24)
            pf.line_spacing_rule = WD_LINE_SPACING.EXACTLY
            pf.space_before = Pt(8)
            pf.space_after = Pt(2)
            pf.keep_with_next = True
            pf.alignment = WD_ALIGN_PARAGRAPH.LEFT
            set_run(p.add_run(text), east=HEAD_FONT, latin="Arial", size=13, bold=True)
        elif kind == "h2":
            pf.line_spacing = Pt(LINE_PT)
            pf.line_spacing_rule = WD_LINE_SPACING.EXACTLY
            pf.space_before = Pt(3)
            pf.space_after = Pt(0)
            pf.keep_with_next = True
            pf.alignment = WD_ALIGN_PARAGRAPH.LEFT
            set_run(p.add_run(text), east=HEAD_FONT, latin="Arial", size=12, bold=True)
        else:
            pf.line_spacing = Pt(LINE_PT)
            pf.line_spacing_rule = WD_LINE_SPACING.EXACTLY
            pf.first_line_indent = Pt(BODY_PT * 2)
            pf.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
            set_run(p.add_run(text), east=BODY_FONT, latin=LATIN_FONT, size=BODY_PT)

    add_chapter11(doc)

    doc.core_properties.title = f"{SOFT_NAME} {SOFT_VER} {DOC_TITLE}"
    doc.core_properties.author = SOFT_NAME
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    doc.save(OUT_DOCX)
    h1 = sum(1 for k, _ in items if k == "h1")
    h2 = sum(1 for k, _ in items if k == "h2")
    ps = sum(1 for k, _ in items if k == "p")
    chars = sum(len(t) for _, t in items)
    print(f"已生成：{OUT_DOCX}")
    print(f"第 1–10 章：一级标题 {h1}，二级标题 {h2}，正文段落 {ps}，总字符 {chars}")
    print("第 11 章：44 幅页面截图，按 2–3 幅/页卡片排版")


if __name__ == "__main__":
    main()
