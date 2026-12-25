# -*- coding: utf-8 -*-
"""
生成软著登记「程序鉴别材料」源程序清单 docx。

- 页眉：无人车智能调度平台 V1.0    源程序清单
- 页脚：第 X 页 共 NUMPAGES 页（PAGE / NUMPAGES 域）
- A4 纵向；每页严格 50 行，固定行距 14pt；剔除空行，超宽行按显示宽度硬折
- 交存内容：按功能顺序排列的前端 + 后端核心源码，取前连续 30 页（1500 行）
  与后连续 30 页（1500 行），合成 60 页 PDF

用法：
    python gen_copyright_src.py            # 生成 docx
    powershell 调用 Word COM 导出同名 PDF（见 生成说明.md）
"""
from pathlib import Path

from docx import Document
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_LINE_SPACING
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Pt

# ---------------- 可调参数 ----------------
SOFT_NAME = "无人车智能调度平台"
SOFT_VER = "V1.0"
LINES_PER_PAGE = 50
LINE_PT = 14
FONT_SIZE = 8.5
LIMIT = 94                 # 每行最大显示宽度（ASCII 单位，CJK 记 2）
MONO = "Consolas"
CJK = "宋体"

REPO = Path(r"D:/project/VehicleDispatching")
OUT_DIR = REPO / "软著材料"
OUT_DOCX = OUT_DIR / f"源程序清单-{SOFT_NAME}{SOFT_VER}.docx"

# 后端：按「启动入口 → 安全配置 → 公共模型 → 订单 → 车辆 → 调度核心」顺序
BACK_FILES = [
    "back/fsd-bootstrap/src/main/java/com/fsd/bootstrap/FsdCoreApplication.java",
    "back/fsd-bootstrap/src/main/java/com/fsd/bootstrap/config/WebMvcSecurityConfig.java",
    "back/fsd-common/src/main/java/com/fsd/common/model/ApiResponse.java",
    "back/fsd-common/src/main/java/com/fsd/common/enums/OrderStatus.java",
    "back/fsd-common/src/main/java/com/fsd/common/enums/DispatchTaskStatus.java",
    "back/fsd-common/src/main/java/com/fsd/common/exception/BusinessException.java",
    "back/fsd-order/src/main/java/com/fsd/order/controller/OrderController.java",
    "back/fsd-order/src/main/java/com/fsd/order/dto/OrderCreateRequest.java",
    "back/fsd-order/src/main/java/com/fsd/order/entity/OrderEntity.java",
    "back/fsd-order/src/main/java/com/fsd/order/service/impl/OrderServiceImpl.java",
    "back/fsd-order/src/main/java/com/fsd/order/service/impl/OrderStateServiceImpl.java",
    "back/fsd-vehicle/src/main/java/com/fsd/vehicle/entity/VehicleEntity.java",
    "back/fsd-vehicle/src/main/java/com/fsd/vehicle/service/impl/VehicleServiceImpl.java",
    "back/fsd-dispatch/src/main/java/com/fsd/dispatch/controller/DispatchController.java",
    "back/fsd-dispatch/src/main/java/com/fsd/dispatch/dispatch/DispatchVehicleAssignServiceImpl.java",
    "back/fsd-dispatch/src/main/java/com/fsd/dispatch/core/GravityPolicy.java",
    "back/fsd-dispatch/src/main/java/com/fsd/dispatch/policy/DecisionPolicyRouter.java",
    "back/fsd-dispatch/src/main/java/com/fsd/dispatch/dispatch/DispatchBatchAssignServiceImpl.java",
    "back/fsd-dispatch/src/main/java/com/fsd/dispatch/mapf/MapfRoutePlannerService.java",
    "back/fsd-dispatch/src/main/java/com/fsd/dispatch/mapf/MapfReservationService.java",
]

# 前端：按「入口 → 路由 → 状态/请求 → API → 订单页面 → 移动端下单」顺序
FRONT_FILES = [
    "front/src/main.ts",
    "front/src/App.vue",
    "front/src/router/index.ts",
    "front/src/stores/auth.ts",
    "front/src/stores/order.ts",
    "front/src/utils/request.ts",
    "front/src/api/order.ts",
    "front/src/api/task.ts",
    "front/src/api/dispatch.ts",
    "front/src/views/order/List.vue",
    "front/src/views/order/Detail.vue",
    "front/src/views/mobile/ParkOrder.vue",
]


def cw(ch: str) -> int:
    """字符显示宽度：CJK/全角按 2，其余按 1"""
    o = ord(ch)
    if (0x1100 <= o <= 0x115F or 0x2E80 <= o <= 0xA4CF
            or 0xAC00 <= o <= 0xD7A3 or 0xF900 <= o <= 0xFAFF
            or 0xFE30 <= o <= 0xFE6F or 0xFF00 <= o <= 0xFF60
            or 0xFFE0 <= o <= 0xFFE6):
        return 2
    return 1


BREAK_AFTER = set(",;({[>+=&|)]}.，。；：、）】》")


def wrap(line: str, limit: int = LIMIT):
    """按显示宽度折行：优先在空格或标点处断开，找不到合适断点再硬切，
    保证段落不自动换行（从而严格 50 行/页），并尽量避免把标识符劈成两半。"""
    line = line.replace("\t", "    ").rstrip()
    if not line.strip():
        return []
    out = []
    rest = line
    while True:
        w = 0
        cut = 0          # 当前行能容纳的字符数
        for ch in rest:
            c = cw(ch)
            if w + c > limit:
                break
            w += c
            cut += 1
        if cut >= len(rest):
            out.append(rest)
            break
        # 在 [cut 的 60%, cut] 区间内从后向前找语义断点
        lo = max(1, int(cut * 0.6))
        pos = 0
        for i in range(cut, lo - 1, -1):
            ch = rest[i - 1]
            if ch == " ":
                pos = i          # 以空格结尾，掐掉该空格
                break
            if ch in BREAK_AFTER:
                pos = i
                break
        if pos == 0:
            pos = cut
        seg = rest[:pos].rstrip()
        if seg:
            out.append(seg)
        rest = rest[pos:].lstrip()
        if not rest:
            break
    return out


def set_font(run, name=MONO, size=FONT_SIZE, cjk=CJK):
    run.font.name = name
    run.font.size = Pt(size)
    rPr = run._element.get_or_add_rPr()
    rFonts = rPr.get_or_add_rFonts()
    rFonts.set(qn("w:ascii"), name)
    rFonts.set(qn("w:hAnsi"), name)
    rFonts.set(qn("w:eastAsia"), cjk)


def add_field(paragraph, instr: str):
    """插入 Word 域（PAGE / NUMPAGES），置 dirty 让 Word 排版时自动重算"""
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
    set_font(run, CJK, 9, CJK)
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
    set_font(hp.add_run(f"{SOFT_NAME} {SOFT_VER}    源程序清单"), CJK, 9, CJK)
    add_paragraph_border(hp, "bottom")

    fp = sec.footer.paragraphs[0]
    fp.alignment = WD_ALIGN_PARAGRAPH.CENTER
    fp.paragraph_format.space_before = Pt(0)
    fp.paragraph_format.space_after = Pt(0)
    fp.paragraph_format.line_spacing = Pt(12)
    add_paragraph_border(fp, "top")
    set_font(fp.add_run("第 "), CJK, 9, CJK)
    add_field(fp, "PAGE")
    set_font(fp.add_run(" 页  共 "), CJK, 9, CJK)
    add_field(fp, "NUMPAGES")
    set_font(fp.add_run(" 页"), CJK, 9, CJK)


def collect_rows(files):
    rows = []
    stat = []
    for rel in files:
        p = REPO / rel
        if not p.exists():
            raise FileNotFoundError(rel)
        raw = p.read_text(encoding="utf-8-sig", errors="replace").splitlines()
        body = []
        for ln in raw:
            body.extend(wrap(ln))
        parts = rel.split("/")
        if parts[0] == "back":
            tag = f"[{parts[1]}] {parts[-1]}"
        else:
            tag = f"[front] {'/'.join(parts[2:])}"
        marker = f"// ===== 源文件：{tag} ====="
        assert len(wrap(marker)) == 1, marker
        rows.append((marker, True))
        rows.extend((seg, False) for seg in body)
        stat.append((rel, len(raw), len(body)))
    return rows, stat


def main():
    back_rows, back_stat = collect_rows(BACK_FILES)
    front_rows, front_stat = collect_rows(FRONT_FILES)
    all_rows = back_rows + front_rows
    total = len(all_rows)
    if len(back_rows) < 1500 or len(front_rows) < 1500:
        raise SystemExit("素材不足：前后端各自需要不少于 1500 个排版行")
    selected = all_rows[:1500] + all_rows[-1500:]
    assert len(selected) == 60 * LINES_PER_PAGE

    OUT_DIR.mkdir(parents=True, exist_ok=True)
    doc = Document()
    style = doc.styles["Normal"]
    style.font.name = MONO
    style.font.size = Pt(FONT_SIZE)
    style.paragraph_format.space_before = Pt(0)
    style.paragraph_format.space_after = Pt(0)
    style.paragraph_format.line_spacing = Pt(LINE_PT)
    style.paragraph_format.line_spacing_rule = WD_LINE_SPACING.EXACTLY
    # 关闭中英文自动间距，避免导出的 PDF 与源码之间出现多余空格
    pPr = style.element.get_or_add_pPr()
    spacing = pPr.find(qn("w:spacing"))
    for tag in ("w:autoSpaceDE", "w:autoSpaceDN"):
        el = OxmlElement(tag)
        el.set(qn("w:val"), "0")
        if spacing is not None:
            spacing.addprevious(el)
        else:
            pPr.append(el)
    build_page_setup(doc)

    for idx, (text, _) in enumerate(selected):
        p = doc.add_paragraph()
        pf = p.paragraph_format
        pf.space_before = Pt(0)
        pf.space_after = Pt(0)
        pf.line_spacing = Pt(LINE_PT)
        pf.line_spacing_rule = WD_LINE_SPACING.EXACTLY
        pf.widow_control = False
        if idx and idx % LINES_PER_PAGE == 0:
            pf.page_break_before = True
        set_font(p.add_run(text if text else " "))

    doc.core_properties.title = f"{SOFT_NAME} {SOFT_VER} 源程序清单"
    doc.core_properties.author = SOFT_NAME
    doc.save(OUT_DOCX)

    print(f"已生成：{OUT_DOCX}")
    print(f"后端排版行 {len(back_rows)}，前端排版行 {len(front_rows)}，合计 {total}")
    print(f"交存：前 30 页 1500 行 + 后 30 页 1500 行 = {len(selected)} 行 / 60 页")
    print("后端文件：")
    for rel, raw, shown in back_stat:
        print(f"  {raw:5d} 行 -> {shown:5d} 排版行  {rel}")
    print("前端文件：")
    for rel, raw, shown in front_stat:
        print(f"  {raw:5d} 行 -> {shown:5d} 排版行  {rel}")


if __name__ == "__main__":
    main()
