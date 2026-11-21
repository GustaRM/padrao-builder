"""Gera o diagrama UML (estilo ferramenta de desenho, fundo quadriculado)."""
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
from matplotlib.patches import Rectangle, FancyArrowPatch

LH, PAD, NAME_H = 0.52, 0.25, 0.75

def novo(W_UN, H_UN, w_in):
    global ax, fig
    fig, ax = plt.subplots(figsize=(w_in, w_in * H_UN / W_UN))
    ax.set_xlim(0, W_UN); ax.set_ylim(0, H_UN); ax.set_aspect("equal"); ax.axis("off")
    for i in range(W_UN + 1):
        ax.plot([i, i], [0, H_UN], color="#E3E3E3", lw=0.6, zorder=0)
    for j in range(H_UN + 1):
        ax.plot([0, W_UN], [j, j], color="#E3E3E3", lw=0.6, zorder=0)

def box(cx, top, w, name, stereo=None, attrs=(), methods=()):
    h_name = NAME_H * (2 if stereo else 1) + (0.15 if stereo else 0)
    h_attr = max(len(attrs), 1) * LH + PAD
    h_meth = max(len(methods), 1) * LH + PAD
    h = h_name + h_attr + h_meth
    x0, y0 = cx - w / 2, top - h
    ax.add_patch(Rectangle((x0, y0), w, h, fc="white", ec="black", lw=1.4, zorder=2))
    ax.plot([x0, x0 + w], [top - h_name] * 2, color="black", lw=1.2, zorder=3)
    ax.plot([x0, x0 + w], [top - h_name - h_attr] * 2, color="black", lw=1.2, zorder=3)
    ty = top - 0.45
    if stereo:
        ax.text(cx, ty, f"«{stereo}»", ha="center", va="center", fontsize=9, zorder=4)
        ty -= 0.65
    ax.text(cx, ty, name, ha="center", va="center", fontsize=11, fontweight="bold", zorder=4)
    for k, a in enumerate(attrs):
        ax.text(x0 + 0.25, top - h_name - PAD / 2 - LH * (k + .5), a, ha="left", va="center", fontsize=8.5, zorder=4)
    for k, m in enumerate(methods):
        ax.text(x0 + 0.25, top - h_name - h_attr - PAD / 2 - LH * (k + .5), m, ha="left", va="center", fontsize=8.5, zorder=4)
    return dict(cx=cx, cy=(top + y0) / 2, top=top, bottom=y0, left=x0, right=x0 + w)

def line(pts, dashed=False):
    xs, ys = zip(*pts)
    ax.plot(xs, ys, color="black", lw=1.3, zorder=1, linestyle=(0, (5, 4)) if dashed else "-")

def arrow(p0, p1, style, dashed=False):
    a = FancyArrowPatch(p0, p1, arrowstyle=style, mutation_scale=22 if "|" in style else 18, lw=1.3,
                        color="black", zorder=1, shrinkA=0, shrinkB=0,
                        linestyle=(0, (5, 4)) if dashed else "-")
    if "|" in style:
        a.set_facecolor("white")
    ax.add_patch(a)

def legenda(x, y, titulo, itens):
    ax.text(x, y, titulo, fontsize=9.5, fontweight="bold")
    for k, t in enumerate(itens):
        ax.text(x, y - 0.9 - k * 0.8, f"• {t}", fontsize=8.5)

def salvar(nome="diagrama-uml.png"):
    plt.savefig(nome, dpi=140, bbox_inches="tight", facecolor="white")
novo(74, 34, 25)
cli = box(8, 32, 12, "Main", None, [], ["+ main(args)"])
b = box(38, 32, 32, "PrescricaoBuilder", "Builder",
        ["- paciente: String", "- medico: String", "- crm: String", "- medicamentos: List<Medicamento>", "- observacoes: String", "- validadeDias: int = 30", "- controleEspecial: boolean"],
        ["+ paraPaciente(p): PrescricaoBuilder", "+ prescritaPor(medico, crm): PrescricaoBuilder", "+ adicionarMedicamento(nome, dosagem, posologia): PrescricaoBuilder",
         "+ comObservacoes(obs): PrescricaoBuilder", "+ comValidadeDias(dias): PrescricaoBuilder", "+ deControleEspecial(): PrescricaoBuilder", "+ build(): Prescricao"])
p = box(20, 17, 28, "Prescricao", "Product",
        ["- paciente: String", "- medico: String", "- crm: String", "- medicamentos: List<Medicamento>", "- observacoes: String", "- validadeDias: int", "- controleEspecial: boolean"],
        ["~ Prescricao(...)", "+ getPaciente(): String", "+ getMedico(): String", "+ getCrm(): String", "+ getMedicamentos(): List<Medicamento>",
         "+ getValidadeDias(): int", "+ isControleEspecial(): boolean", "+ emitir(): String"])
m = box(60, 17, 24, "Medicamento", None, ["- nome: String", "- dosagem: String", "- posologia: String"],
        ["+ getNome(): String", "+ getDosagem(): String", "+ getPosologia(): String", "+ toString(): String"])
arrow((cli["right"], 30.5), (b["left"], 30.5), "->", True)
arrow((26, b["bottom"]), (26, p["top"]), "->", True)
ax.text(26.4, (b["bottom"] + p["top"]) / 2, "«cria»", fontsize=9)
arrow((52, b["bottom"]), (52, m["top"]), "->")
ax.text(52.4, (b["bottom"] + m["top"]) / 2, "medicamentos 0..*", fontsize=9)
arrow((p["right"], 14), (m["left"], 14), "->")
ax.text(p["right"] + 0.4, 14.4, "medicamentos 1..*", fontsize=9)
legenda(49, 8, "Legenda", ["PrescricaoBuilder = Builder (interface fluente)", "Prescricao = Product (imutável, só criada pelo build())",
                           "build() valida as regras antes de criar", "Dependência «cria»: tracejada com seta aberta"])
salvar("diagrama-uml.png")
