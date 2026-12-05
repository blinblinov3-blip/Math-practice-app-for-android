#!/usr/bin/env python3
"""
Writes the pilot lesson's OATutor-format content pool for IM Grade 6 Unit 1 Lesson 1 "Tiling the Plane".

Source: IM 6–8 Math (first edition), Grade 6, Unit 1, Lesson 1, https://im.kendallhunt.com/MS/teachers/1/1/1/index.html
(practice: .../1/1/1/practice.html). CC BY 4.0. Question stems marked source="IM" are IM's wording, adapted only
where a phone needs a gradable answer; source="Math Mastery" items are new questions written for this app.

Layout (OATutor-Content, https://github.com/CAHLR/OATutor-Content):
  content-pool/<pid>/<pid>.json
  content-pool/<pid>/steps/<sid>/<sid>.json
  content-pool/<pid>/steps/<sid>/tutoring/<sid>DefaultPathway.json
plus index.json, skillModel.json and bktParams.json. Extension fields are documented in docs/COURSE_PILOT.md.

Every arithmetic fact below is computed here, and the script refuses to write a variant where a distractor
equals the answer. Run from the repo root:  python3 tools/course/author_lesson_6_1_1.py
"""
import json, os, shutil
from fractions import Fraction

ROOT = "app/src/main/assets/course/im-g6/lessons/6.1.1"
POOL = os.path.join(ROOT, "content-pool")
IM_URL = "https://im.kendallhunt.com/MS/teachers/1/1/1/index.html"
IM_PRACTICE_URL = "https://im.kendallhunt.com/MS/teachers/1/1/1/practice.html"
OER_IM = f"Illustrative Mathematics, IM 6–8 Math (first edition), Grade 6 Unit 1 Lesson 1 <{IM_URL}>"
LICENSE_IM = "CC BY 4.0"
OER_OWN = "Math Mastery (written for this app)"
LESSON = "6.1.1 Tiling the Plane"
COURSE = "Math Mastery Grade 6 (pilot)"

SKILL_TILE = "g6.1.1.tile-compare"
SKILL_AREA = "g6.1.1.area-meaning"

problems = []
skill_model = {}


def var(values):
    return [str(v) for v in values]


def problem(pid, title, steps, *, source, role="check", body="", variabilization=None, source_note=""):
    oer = OER_IM if source == "IM" else OER_OWN
    lic = LICENSE_IM if source == "IM" else "CC BY 4.0"
    p = {
        "id": pid, "title": title, "body": body,
        "variabilization": variabilization or {},
        "oer": oer, "license": lic,
        "lesson": LESSON, "lessonId": "6.1.1", "courseName": COURSE,
        "role": role, "source": source, "sourceNote": source_note,
    }
    problems.append((p, steps))
    return p


def hint(hid, text, title="Hint", bottom_out=False, deps=None):
    return {"id": hid, "type": "hint", "dependencies": deps or [], "title": title, "text": text,
            "variabilization": {}, "bottomOut": bottom_out}


def scaffold(hid, text, answer, *, problem_type="TextBox", answer_type="arithmetic", choices=None, title="Try this step", deps=None):
    d = {"id": hid, "type": "scaffold", "dependencies": deps or [], "title": title, "text": text,
         "problemType": problem_type, "answerType": answer_type, "hintAnswer": answer if isinstance(answer, list) else [answer],
         "variabilization": {}, "bottomOut": False}
    if choices:
        d["choices"] = choices
    return d


def step(sid, body, answer, *, ptype, skill, track, tier, pathway, choices=None, figure=None, misconceptions=None,
         worked=None, explanation="", answer_type=None, unit=None):
    s = {
        "id": sid, "stepTitle": "", "stepBody": body,
        "stepAnswer": answer if isinstance(answer, list) else [answer],
        "problemType": ptype,
        "answerType": answer_type or ("arithmetic" if ptype == "TextBox" else "string"),
        "variabilization": {},
        "track": track, "tier": tier,
        "misconceptions": misconceptions or [],
        "workedSteps": worked or [],
        "explanation": explanation,
    }
    if choices:
        s["choices"] = choices
    if figure:
        s["figure"] = figure
    if unit:
        s["unit"] = unit
    skill_model[sid] = [skill]
    return s, pathway


def mis(when, feedback, *, value=None, eedi=None, source=None):
    m = {"when": when, "feedback": feedback}
    if value is not None:
        m["value"] = value
    if eedi:
        m["eedi"] = eedi
    m["source"] = source or ("Eedi" if eedi else "Math Mastery")
    return m


# ----------------------------------------------------------------------------------------------------------------
# Explore 1.2 (Full path only): guided, ungraded questions on IM's Pattern A / Pattern B (8 hexagons each; every
# hexagon has 3 red trapezoids, 4 blue rhombuses and 7 green triangles).
# ----------------------------------------------------------------------------------------------------------------
problem("im611e1", "Count the shapes in one hexagon", [
    step("im611e1a", "Look at one hexagon in your pattern. How many green triangles are in it?", "7",
         ptype="TextBox", skill=SKILL_TILE, track="how", tier=1, pathway=[
             hint("im611e1a-h1", "Turn on \"Show one hexagon\" and count only the green pieces inside the outlined hexagon."),
         ], explanation="Each hexagon in both patterns has 7 green triangles, 4 blue rhombuses and 3 red trapezoids."),
], source="IM", role="explore", source_note="IM 6.1.1 Activity 1.2, teacher prompt: \"How many green triangles, blue rhombuses, and red trapezoids are in each pattern?\"")

problem("im611e2", "Match a trapezoid with triangles", [
    step("im611e2a", "Drag a green triangle onto a red trapezoid. How many green triangles match up exactly with one red trapezoid?", "3",
         ptype="TextBox", skill=SKILL_TILE, track="how", tier=1, pathway=[
             hint("im611e2a-h1", "Place triangles side by side on top of the trapezoid until they cover it with no gaps and no overlaps."),
         ], explanation="3 triangles match one trapezoid exactly, and 2 triangles match one rhombus exactly, so a trapezoid has the same area as 3 triangles and a rhombus has the same area as 2 triangles."),
], source="IM", role="explore", source_note="IM 6.1.1 Activity 1.2, teacher prompt: \"Three triangles is equivalent to how many trapezoids?\"")

problem("im611e3", "More red, green, or blue?", [
    step("im611e3a", "In your pattern, which shape covers more of the plane: blue rhombuses, red trapezoids, or green triangles?",
         "Red trapezoids", ptype="MultipleChoice", skill=SKILL_TILE, track="how", tier=2,
         choices=["Blue rhombuses", "Red trapezoids", "Green triangles"], pathway=[
             hint("im611e3a-h1", "Counting pieces is not enough: the pieces are different sizes. Write every color in the same unit, such as green triangles."),
             hint("im611e3a-h2", "In one hexagon: 3 trapezoids, each matching 3 triangles; 4 rhombuses, each matching 2 triangles; and 7 triangles."),
         ], misconceptions=[
             mis("answer", "There are more green pieces (7 in each hexagon), but a triangle is the smallest piece. Do 2 triangles cover more of the plane than 1 trapezoid?",
                 value="Green triangles", source="IM"),
             mis("answer", "Each rhombus matches 2 triangles, so the 4 rhombuses in a hexagon cover as much as 8 triangles. Compare that with the trapezoids in the same unit.",
                 value="Blue rhombuses"),
         ], explanation="In each hexagon the 3 trapezoids cover as much as 9 triangles, the 4 rhombuses as much as 8 triangles, and the 7 triangles as much as 7. In the whole pattern: 24 trapezoids match 72 triangles, 32 rhombuses match 64 triangles, and there are 56 triangles. Red covers the most."),
], source="IM", role="explore", source_note="IM 6.1.1 Activity 1.2 student question (\"Explain how you know\" is discussed in the explanation).")

# ----------------------------------------------------------------------------------------------------------------
# Check / practice bank. HOW = solving; WHY = rules and reasons.
# ----------------------------------------------------------------------------------------------------------------

# --- t1 (tile, how, tier 1): rhombuses to triangles --------------------------------------------------------------
R = [2, 3, 4, 5, 6]
problem("im611t1", "Triangles and rhombuses", [
    step("im611t1a", "Two green triangles match up exactly with one blue rhombus. How many green triangles cover the same amount of the plane as @{r} blue rhombuses?",
         "@{ans}", ptype="TextBox", skill=SKILL_TILE, track="how", tier=1, unit="triangles",
         figure={"type": "pattern-blocks", "show": ["rhombus", "triangle"], "matching": "rhombus",
                 "alt": "A blue rhombus with two green triangles placed on top of it so that they match up exactly."},
         pathway=[
             hint("im611t1a-h1", "Shapes that match up exactly have the same area. So every rhombus can be swapped for the triangles that match it.", title="Rule"),
             scaffold("im611t1a-s1", "How many green triangles match up exactly with one blue rhombus?", "2"),
             hint("im611t1a-h2", "Each rhombus needs its own triangles. Multiply the number of rhombuses by the number of triangles in one rhombus."),
             hint("im611t1a-h3", "@{r} rhombuses × 2 triangles each = @{ans} triangles.", title="Answer", bottom_out=True),
         ],
         misconceptions=[
             mis("answer", "That counts one triangle for each rhombus. But a rhombus is bigger: it takes 2 triangles to match one rhombus.",
                 value="@{r}", source="IM"),
         ],
         worked=[{"label": "Triangles", "expr": "@{r}*2"}],
         explanation="Each rhombus matches 2 triangles, so @{r} rhombuses match @{r} × 2 = @{ans} triangles."),
], source="Math Mastery", variabilization={"r": var(R), "ans": var([2 * r for r in R])},
   source_note="Based on IM 6.1.1 Activity 1.2: two green triangles match one blue rhombus.")

# --- t2 (tile, how, tier 2): trapezoids to triangles ------------------------------------------------------------
T = [24, 16, 32, 40]
for t in T:
    assert 3 * t not in (t, 2 * t, t + 3)
problem("im611t2", "Trapezoids and triangles", [
    step("im611t2a", "Three green triangles match up exactly with one red trapezoid. A tiling pattern has @{t} red trapezoids. How many green triangles would cover the same amount of the plane as all of the red trapezoids?",
         "@{ans}", ptype="TextBox", skill=SKILL_TILE, track="how", tier=2, unit="triangles",
         figure={"type": "pattern-blocks", "show": ["trapezoid", "triangle"], "matching": "trapezoid",
                 "alt": "A red trapezoid with three green triangles placed on top of it so that they match up exactly."},
         pathway=[
             hint("im611t2a-h1", "Shapes that match up exactly cover the same amount of the plane. Write the trapezoids in the unit \"triangles\".", title="Rule"),
             scaffold("im611t2a-s1", "How many green triangles match one red trapezoid?", "3"),
             hint("im611t2a-h2", "Every trapezoid is worth the same number of triangles, so multiply."),
             hint("im611t2a-h3", "@{t} trapezoids × 3 triangles each = @{ans} triangles.", title="Answer", bottom_out=True),
         ],
         misconceptions=[
             mis("answer", "That is the number of trapezoids, not triangles. Each trapezoid is as big as 3 triangles, so the triangles needed is 3 times as many.",
                 value="@{t}", source="IM"),
             mis("answer", "2 triangles match a rhombus. A trapezoid is bigger: it takes 3 triangles to match it.",
                 value="@{t2}"),
         ],
         worked=[{"label": "Triangles", "expr": "@{t}*3"}],
         explanation="One trapezoid matches 3 triangles, so @{t} trapezoids match @{t} × 3 = @{ans} triangles."),
], source="Math Mastery", variabilization={"t": var(T), "t2": var([2 * t for t in T]), "ans": var([3 * t for t in T])},
   source_note="Based on IM 6.1.1 Activity 1.2 synthesis: 24 red trapezoids have the same area as 72 triangles.")

# --- t3 (tile, how, tier 3): which color covers most --------------------------------------------------------------
V3 = [(2, 5, 6), (3, 2, 8), (4, 1, 9), (1, 6, 10)]
names = {"t": "Red trapezoids", "r": "Blue rhombuses", "g": "Green triangles"}
t3_ans = []
for (t, r, g) in V3:
    areas = {"t": 3 * t, "r": 2 * r, "g": g}
    best = max(areas, key=areas.get)
    assert sorted(areas.values())[-1] != sorted(areas.values())[-2], "tie"
    most_pieces = max({"t": t, "r": r, "g": g}.items(), key=lambda kv: kv[1])[0]
    assert most_pieces == "g" and best != "g"
    t3_ans.append(names[best])
problem("im611t3", "Which color covers the most?", [
    step("im611t3a", "In each hexagon of a tiling there are @{t} red trapezoids, @{r} blue rhombuses, and @{g} green triangles. A trapezoid matches 3 triangles and a rhombus matches 2 triangles. Which color covers the most of the plane?",
         "@{ans}", ptype="MultipleChoice", skill=SKILL_TILE, track="how", tier=3,
         choices=["Blue rhombuses", "Red trapezoids", "Green triangles", "They all cover the same amount"],
         pathway=[
             hint("im611t3a-h1", "The color with the most pieces does not have to cover the most. Compare all three colors in the same unit: green triangles.", title="Rule"),
             scaffold("im611t3a-s1", "How many green triangles cover the same amount of the plane as the @{t} red trapezoids?", "@{t3}"),
             scaffold("im611t3a-s2", "How many green triangles cover the same amount of the plane as the @{r} blue rhombuses?", "@{r2}"),
             hint("im611t3a-h2", "Now compare the three amounts, all written in triangles."),
             hint("im611t3a-h3", "Trapezoids: @{t3} triangles. Rhombuses: @{r2} triangles. Triangles: @{g}. So the answer is @{ans}.", title="Answer", bottom_out=True),
         ],
         misconceptions=[
             mis("answer", "There are more green pieces, but each triangle is the smallest piece. Do 2 triangles cover more of the plane than 1 trapezoid? Compare in the same unit.",
                 value="Green triangles", source="IM"),
             mis("answer", "The amounts are different once every color is written in triangles. Check by converting the trapezoids and the rhombuses to triangles.",
                 value="They all cover the same amount"),
         ],
         worked=[{"label": "Red trapezoids, in triangles", "expr": "@{t}*3"}, {"label": "Blue rhombuses, in triangles", "expr": "@{r}*2"}],
         explanation="Written in triangles: red @{t} × 3 = @{t3}, blue @{r} × 2 = @{r2}, green @{g}. @{ans} cover the most."),
], source="Math Mastery",
   variabilization={"t": var([v[0] for v in V3]), "r": var([v[1] for v in V3]), "g": var([v[2] for v in V3]),
                    "t3": var([3 * v[0] for v in V3]), "r2": var([2 * v[1] for v in V3]), "ans": t3_ans},
   source_note="Same reasoning as IM 6.1.1 Activity 1.2, with new counts.")

# --- t4 (tile, how, tier 2): IM practice problem 1 ----------------------------------------------------------------
problem("im611t4", "Large, medium, or small squares", [
    step("im611t4a", "Which square—large, medium, or small—covers more of the plane?",
         "Large squares", ptype="MultipleChoice", skill=SKILL_TILE, track="how", tier=2,
         choices=["Large squares", "Medium squares", "Small squares", "All the squares cover the same amount"],
         figure={"type": "squares-pattern",
                 "alt": "A plane covered by a pattern of squares. There are 5 large squares, 10 medium squares, and 10 small squares. A large square is 3 small squares wide and a medium square is 2 small squares wide."},
         pathway=[
             hint("im611t4a-h1", "Counting squares is not enough, because the squares are different sizes. Measure every kind with the same unit: the small square.", title="Rule"),
             scaffold("im611t4a-s1", "How many small squares would match up exactly with one medium square?", "4"),
             scaffold("im611t4a-s2", "How many small squares would match up exactly with one large square?", "9"),
             hint("im611t4a-h2", "Now find how many small squares match all of the large squares, then all of the medium squares, then compare."),
             hint("im611t4a-h3", "Large: 5 × 9 = 45 small squares. Medium: 10 × 4 = 40. Small: 10. The large squares cover more.", title="Answer", bottom_out=True),
         ],
         misconceptions=[
             mis("answer", "There are more medium squares (10) than large squares (5), but a large square is much bigger: it matches 9 small squares, while a medium square matches 4. Compare in small squares.",
                 value="Medium squares", source="IM"),
             mis("answer", "Squares can be different sizes, so they can cover different amounts of the plane. A large square is 3 small squares wide and a medium square is 2 wide.",
                 value="All the squares cover the same amount", eedi="17974"),
             mis("answer", "The small squares are the smallest pieces: 10 of them cover as much as 10 small squares. Compare that with the large and medium squares written in small squares.",
                 value="Small squares"),
         ],
         worked=[{"label": "Large squares, in small squares", "expr": "5*9"}, {"label": "Medium squares, in small squares", "expr": "10*4"},
                 {"label": "Small squares", "expr": "10*1"}],
         explanation="Measured in small squares: the 5 large squares cover 45, the 10 medium squares cover 40, and the 10 small squares cover 10. The large squares cover more of the plane."),
], source="IM", source_note="IM 6.1.1 Practice Problem 1 (the figure is redrawn; \"Explain your reasoning\" is in the explanation).")

# --- t5 (area, how, tier 2): IM practice problem 5 ----------------------------------------------------------------
V5 = [(5, 3, 2, 3, 2, 1), (4, 3, 2, 2, 2, 1), (6, 2, 2, 3, 1, 2), (3, 4, 3, 2, 3, 1)]
cols = {k: [] for k in "a b c p q s w h bc wp ans encl perim ovl".split()}
for (a, b, c, p, q, s) in V5:
    w, h = a + b + c, p + q + s
    ans = w * p + (b + c) * q + c * s
    assert ans == a * p + b * (p + q) + c * h == w * h - a * (q + s) - b * s
    encl, perim, wp = w * h, 2 * w + 2 * h, w * p
    ovl = w * p + (b + c) * (p + q) + c * h
    assert len({ans, encl, perim, wp, ovl}) == 5, (a, b, c, p, q, s)
    for k, v in zip("a b c p q s w h bc wp ans encl perim ovl".split(), [a, b, c, p, q, s, w, h, b + c, wp, ans, encl, perim, ovl]):
        cols[k].append(v)
problem("im611t5", "Area of a stepped figure", [
    step("im611t5a", "All angles are right angles. What is the area of the shaded figure, in square units?",
         "@{ans}", ptype="TextBox", skill=SKILL_AREA, track="how", tier=2, unit="square units",
         figure={"type": "staircase", "a": "@{a}", "b": "@{b}", "c": "@{c}", "p": "@{p}", "q": "@{q}", "s": "@{s}",
                 "alt": "A shaded figure with straight sides and right angles. The bottom is @{w} units and the right side is @{h} units. The left side rises @{p} units, then the top goes across @{a} units, up @{q} units, across @{b} units, up @{s} unit(s), and across @{c} units to the right side."},
         pathway=[
             hint("im611t5a-h1", "Area is the number of unit squares that cover the figure. You can cut the figure into rectangles with no gaps and no overlaps, find each area, and add.", title="Rule"),
             scaffold("im611t5a-s1", "Start with the bottom rectangle: it is @{w} units wide and @{p} units tall. What is its area?", "@{wp}"),
             hint("im611t5a-h2", "Above the bottom rectangle there is a rectangle @{bc} units wide and @{q} units tall, and on top of that one, a rectangle @{c} units wide and @{s} unit(s) tall. Add all three areas."),
             hint("im611t5a-h3", "@{w} × @{p} + @{bc} × @{q} + @{c} × @{s} = @{ans} square units.", title="Answer", bottom_out=True),
         ],
         misconceptions=[
             mis("answer", "That is the area of the whole @{w}-by-@{h} rectangle around the figure. The figure does not fill that rectangle: the empty steps in the top left are not part of it.",
                 value="@{encl}", eedi="22088"),
             mis("answer", "That is the distance around the figure (its perimeter). Area counts the unit squares inside, not the length around the outside.",
                 value="@{perim}", eedi="25814"),
             mis("answer", "That is only the bottom rectangle. The figure also has the rectangles stacked on top of it; add their areas too.",
                 value="@{wp}", eedi="29004"),
             mis("answer", "Some rectangles overlap in that split, so part of the figure was counted twice. Cut it into pieces that do not overlap.",
                 value="@{ovl}", eedi="22981"),
         ],
         worked=[{"label": "Way 1: three rectangles stacked", "expr": "@{w}*@{p}+@{bc}*@{q}+@{c}*@{s}"},
                 {"label": "Way 2: the big rectangle minus the empty corners", "expr": "@{w}*@{h}-@{a}*(@{q}+@{s})-@{b}*@{s}"}],
         explanation="Two ways give the same area. Way 1: cut the figure into three rectangles and add. Way 2: start with the @{w}-by-@{h} rectangle and take away the empty corners. Both give @{ans} square units, because cutting and rearranging does not change the area."),
], source="IM", variabilization={k: var(v) for k, v in cols.items()},
   source_note="IM 6.1.1 Practice Problem 5 (first variant uses IM's figure; others change the side lengths). IM asks for two ways; both are shown after you answer.")

# --- t6 (area, how, tier 3): IM practice problem 6 ----------------------------------------------------------------
assert Fraction(7) * Fraction(3, 4) == Fraction(21, 4) and Fraction(5, 2) ** 2 == Fraction(25, 4)
problem("im611t6", "Rectangle or square?", [
    step("im611t6a", "Which shape has a larger area: a rectangle that is 7 inches by ¾ inch, or a square with side length of 2½ inches?",
         "The square", ptype="MultipleChoice", skill=SKILL_AREA, track="how", tier=3,
         choices=["The rectangle", "The square", "They have the same area"],
         pathway=[
             hint("im611t6a-h1", "Compare the areas, not the side lengths. The area of a rectangle is its length times its width, because that counts the square units (and parts of square units) that cover it.", title="Rule"),
             scaffold("im611t6a-s1", "What is the area of the rectangle, in square inches?", "21/4"),
             scaffold("im611t6a-s2", "What is the area of the square, in square inches?", "25/4"),
             hint("im611t6a-h2", "Both areas are in fourths of a square inch, so compare the numerators."),
             hint("im611t6a-h3", "Rectangle: 7 × ¾ = 21/4 square inches. Square: 2½ × 2½ = 25/4 square inches. The square is larger.", title="Answer", bottom_out=True),
         ],
         misconceptions=[
             mis("answer", "The rectangle has the longest side (7 inches), but it is less than 1 inch wide. Comparing one side is not enough: compare the areas.",
                 value="The rectangle", eedi="20484"),
             mis("answer", "Work out each area: 7 × ¾ for the rectangle and 2½ × 2½ for the square. They are not equal.",
                 value="They have the same area"),
         ],
         worked=[{"label": "Rectangle", "expr": "7*3/4"}, {"label": "Square", "expr": "(5/2)^2"}],
         explanation="The rectangle's area is 7 × ¾ = 21/4 = 5¼ square inches. The square's area is 2½ × 2½ = 25/4 = 6¼ square inches. The square has the larger area."),
], source="IM", source_note="IM 6.1.1 Practice Problem 6 (\"Show your reasoning\" is in the scaffolds and explanation).")

# --- t7 (area, how, tier 2): IM practice problem 4 (select all) --------------------------------------------------
P4 = {
    "A": "The area can be found by counting the number of squares that touch the edge of the shape.",
    "B": "It takes 24 grid squares to cover the shape without gaps and overlaps.",
    "C": "The area can be found by multiplying the side lengths that are 6 units and 4 units.",
    "D": "The area can be found by counting the grid squares inside the shape.",
    "E": "The area can be found by adding 4 × 3 and 6 × 2.",
}
assert 4 * 3 + 6 * 2 == 24 and 6 * 4 == 24
problem("im611t7", "Which statements are true?", [
    step("im611t7a", "The area of this shape is 24 square units. Which of these statements is true about the area? Select all that apply.",
         [P4["B"], P4["D"], P4["E"]], ptype="MultipleSelect", skill=SKILL_AREA, track="how", tier=2,
         choices=[P4[k] for k in "ABCDE"],
         figure={"type": "grid-outline", "cols": 10, "rows": 9,
                 "outline": [[2, 7], [8, 7], [8, 5], [7, 5], [7, 2], [3, 2], [3, 5], [2, 5]],
                 "labels": [{"text": "4", "x": 5, "y": 1.5}, {"text": "3", "x": 7.5, "y": 3.5}, {"text": "2", "x": 1.6, "y": 6}, {"text": "6", "x": 5, "y": 7.6}],
                 "alt": "A figure on a grid. Top side of 4 units and a bottom side of 6 units. The lower portion of the figure has sides that are 2 units tall, and the upper portion has sides that are 3 units tall. All angles are right angles."},
         pathway=[
             hint("im611t7a-h1", "Area is the number of unit squares that cover a region without gaps or overlaps. A true statement must count exactly those squares.", title="Rule"),
             hint("im611t7a-h2", "The shape can be cut into a top rectangle and a bottom rectangle that do not overlap. Check each statement against that."),
             hint("im611t7a-h3", "True: B, D and E. A counts only the squares along the edge. C multiplies two sides that are not the length and width of one rectangle; it gives 24 here only by coincidence.", title="Answer", bottom_out=True),
         ],
         misconceptions=[
             mis("selected", "Counting only the squares that touch the edge misses the squares in the middle. Area counts every square inside the shape.",
                 value=P4["A"], eedi="18386"),
             mis("selected", "6 and 4 are the bottom and the top of the shape, not the length and width of one rectangle. Here 6 × 4 happens to be 24, but that is a coincidence: the shape is 5 units tall and is not a rectangle.",
                 value=P4["C"], eedi="18452"),
             mis("onlyOne", "More than one statement can be true. Check every statement, not just the first true one.", eedi="22128"),
             mis("missed", "The shape splits into a 4-by-3 rectangle on top of a 6-by-2 rectangle, with no gaps or overlaps, so adding their areas works.",
                 value=P4["E"]),
             mis("missed", "Counting the grid squares inside the shape is exactly what area means.", value=P4["D"]),
             mis("missed", "Covering the shape with grid squares, without gaps or overlaps, is what its area of 24 square units means.", value=P4["B"]),
         ],
         worked=[{"label": "E: top rectangle plus bottom rectangle", "expr": "4*3+6*2"}],
         explanation="B, D and E are true. B and D describe what area means: the number of grid squares that cover the shape. E splits the shape into a 4-by-3 rectangle and a 6-by-2 rectangle and adds their areas. A and C are not true."),
], source="IM", source_note="IM 6.1.1 Practice Problem 4 (choices verbatim; \"sides lengths\" corrected to \"side lengths\").")

# --- t8 (area, how, tier 1): adapted from IM practice problem 2 ---------------------------------------------------
Q12 = {
    "a": "A rectangle 3 units by 4 units",
    "b": "A rectangle 2 units by 6 units",
    "c": "A rectangle 1 unit by 12 units",
    "d": "A rectangle 5 units by 7 units",
    "e": "A square 3 units by 3 units",
}
assert 3 * 4 == 2 * 6 == 1 * 12 == 12 and 5 * 7 != 12 and 5 + 7 == 12 and 3 * 3 != 12 and 4 * 3 == 12
problem("im611t8", "Quadrilaterals with an area of 12", [
    step("im611t8a", "Each grid square is 1 square unit. Which of these quadrilaterals have an area of 12 square units? Select all that apply.",
         [Q12["a"], Q12["b"], Q12["c"]], ptype="MultipleSelect", skill=SKILL_AREA, track="how", tier=1,
         choices=[Q12[k] for k in "abcde"],
         pathway=[
             hint("im611t8a-h1", "The area of a rectangle on a grid is the number of unit squares that cover it: rows of squares times squares in each row.", title="Rule"),
             hint("im611t8a-h2", "Picture each one on grid paper: how many rows, and how many squares in each row?"),
             hint("im611t8a-h3", "3 × 4, 2 × 6 and 1 × 12 each make 12 unit squares. 5 × 7 makes 35, and 3 × 3 makes 9.", title="Answer", bottom_out=True),
         ],
         misconceptions=[
             mis("selected", "5 + 7 is 12, but area is not length plus width. A 5-by-7 rectangle has 5 rows of 7 squares, which is 35 square units.",
                 value=Q12["d"], eedi="15823"),
             mis("selected", "A 3-by-3 square has 12 units around its outside, but area counts the squares inside: 3 rows of 3 is 9 square units.",
                 value=Q12["e"], eedi="25814"),
             mis("onlyOne", "Different quadrilaterals can have the same area. Check every choice.", eedi="22128"),
         ],
         worked=[{"label": "3 by 4", "expr": "3*4"}, {"label": "2 by 6", "expr": "2*6"}, {"label": "1 by 12", "expr": "1*12"}],
         explanation="3 by 4, 2 by 6 and 1 by 12 rectangles each cover 12 unit squares, so all three have an area of 12 square units. Different shapes can have the same area."),
], source="IM", source_note="Adapted from IM 6.1.1 Practice Problem 2 (\"Draw three different quadrilaterals, each with an area of 12 square units\"): drawing became choosing.")

# --- t9 (area, how, tier 1): count unit squares ---------------------------------------------------------------------
GRIDS = [["XXX..", "XXX..", "XXXXX", "XXXXX"], ["XXXX", "X...", "XXXX"], ["X..X", "XXXX", "XXXX"], ["XX...", "XXXXX", "XXXXX", "...XX"]]


def grid_stats(rows):
    cells = {(r, c) for r, row in enumerate(rows) for c, ch in enumerate(row) if ch == "X"}
    area = len(cells)
    edges, touching = 0, 0
    for (r, c) in cells:
        k = sum((r + dr, c + dc) not in cells for dr, dc in ((1, 0), (-1, 0), (0, 1), (0, -1)))
        edges += k
        touching += 1 if k else 0
    encl = (max(r for r, _ in cells) - min(r for r, _ in cells) + 1) * (max(c for _, c in cells) - min(c for _, c in cells) + 1)
    return area, edges, touching, encl


g = {"rows": [], "ans": [], "perim": [], "encl": []}
for rows in GRIDS:
    area, perim, touching, encl = grid_stats(rows)
    assert len({area, perim, encl}) == 3, rows
    g["rows"].append("/".join(rows)); g["ans"].append(area); g["perim"].append(perim); g["encl"].append(encl)
problem("im611t9", "Count the unit squares", [
    step("im611t9a", "Each small square on the grid is 1 square unit. What is the area of the shaded region, in square units?",
         "@{ans}", ptype="TextBox", skill=SKILL_AREA, track="how", tier=1, unit="square units",
         figure={"type": "grid-cells", "rows": "@{rows}", "alt": "A shaded region made of whole grid squares on a square grid."},
         pathway=[
             hint("im611t9a-h1", "Area is the number of unit squares that cover the region with no gaps and no overlaps.", title="Rule"),
             hint("im611t9a-h2", "Count row by row so that you count every shaded square once, including the squares in the middle."),
             hint("im611t9a-h3", "The region is covered by @{ans} unit squares, so its area is @{ans} square units.", title="Answer", bottom_out=True),
         ],
         misconceptions=[
             mis("answer", "That counts the unit lengths around the outside (the perimeter). Area counts the squares inside.",
                 value="@{perim}", eedi="25814"),
             mis("answer", "That is the area of the whole rectangle around the region. The unshaded squares are not part of the region.",
                 value="@{encl}", eedi="22088"),
         ],
         explanation="Counting every shaded square once, row by row, gives @{ans} unit squares, so the area is @{ans} square units."),
], source="Math Mastery", variabilization={k: var(v) for k, v in g.items()})

# --- w1 (tile, why): matching means same area ----------------------------------------------------------------------
W1 = ["The two triangles together have the same area as the rhombus.",
      "The rhombus has more area, because it is one big piece.",
      "The triangles have more area, because there are two of them.",
      "You can't tell without measuring the side lengths."]
problem("im611w1", "Why do they have the same area?", [
    step("im611w1a", "Two green triangles are placed on top of a blue rhombus, and they match up exactly. What can you say about their areas?",
         W1[0], ptype="MultipleChoice", skill=SKILL_TILE, track="why", tier=1, choices=W1,
         figure={"type": "pattern-blocks", "show": ["rhombus", "triangle"], "matching": "rhombus",
                 "alt": "A blue rhombus with two green triangles placed on top of it so that they match up exactly."},
         pathway=[hint("im611w1a-h1", "Think about what \"match up exactly\" means: no part of either one sticks out, and there are no gaps.", title="Rule")],
         misconceptions=[
             mis("answer", "One piece is not automatically more than two pieces. They match up exactly, so they cover the same amount of the plane.", value=W1[1], source="IM"),
             mis("answer", "Two pieces are not automatically more than one. They match up exactly, so they cover the same amount of the plane.", value=W1[2], source="IM"),
             mis("answer", "No measuring is needed: if two figures match up exactly when one is placed on the other, they have the same area.", value=W1[3], eedi="28078"),
         ],
         explanation="If two figures can be placed one on top of the other so that they match up exactly, then they have the same area. So 2 triangles have the same area as 1 rhombus."),
], source="IM", source_note="IM 6.1.1 big idea: \"If two figures can be placed one on top of the other so that they match up exactly, then they have the same area.\"")

# --- w2 (tile, why): counting pieces is not enough ----------------------------------------------------------------
W2 = ["No. Each trapezoid matches 3 triangles, so the 3 trapezoids cover as much as 9 triangles, which is more than 7.",
      "Yes. The color with more pieces always covers more of the plane.",
      "Yes. 7 is more than 3, so the triangles cover more.",
      "No. Trapezoids always cover more, because they have 4 sides."]
problem("im611w2", "Do more pieces mean more area?", [
    step("im611w2a", "One hexagon of a tiling has 7 green triangles and 3 red trapezoids. Lin says the green triangles cover more of the hexagon because 7 is more than 3. Do you agree?",
         W2[0], ptype="MultipleChoice", skill=SKILL_TILE, track="why", tier=2, choices=W2,
         pathway=[hint("im611w2a-h1", "Pieces can be different sizes. To compare, write both colors in the same unit.", title="Rule")],
         misconceptions=[
             mis("answer", "Counting pieces does not account for their size. Do 2 triangles cover more of the plane than 1 trapezoid?", value=W2[1], source="IM"),
             mis("answer", "7 pieces is more than 3 pieces, but a trapezoid is as big as 3 triangles. Compare in the same unit.", value=W2[2], source="IM"),
             mis("answer", "The number of sides does not tell you the area. What matters is how many triangles match each trapezoid.", value=W2[3]),
         ],
         explanation="Counting pieces is not enough, because the pieces have different areas. Each trapezoid matches 3 triangles, so 3 trapezoids cover as much as 9 triangles, which is more than the 7 triangles."),
], source="IM", source_note="Based on IM 6.1.1 Activity 1.2 anticipated misconception (counting pieces without accounting for area).")

# --- w3 (area, why): what is area --------------------------------------------------------------------------------
W3 = ["The number of square units that cover the region inside it, without gaps or overlaps.",
      "The total length around the outside of the shape.",
      "The number of squares that touch the edge of the shape.",
      "What you get by multiplying all of the side lengths of the shape."]
problem("im611w3", "What does area mean?", [
    step("im611w3a", "Which statement best describes the area of a two-dimensional shape?",
         W3[0], ptype="MultipleChoice", skill=SKILL_AREA, track="why", tier=1, choices=W3,
         pathway=[hint("im611w3a-h1", "Think about tiling: area is about covering a region, not about its outline.", title="Rule")],
         misconceptions=[
             mis("answer", "The length around the outside is the perimeter. Area is how much of the plane the shape covers.", value=W3[1], eedi="25814"),
             mis("answer", "Squares in the middle count too. Area counts all the unit squares that cover the region.", value=W3[2], eedi="18386"),
             mis("answer", "Multiplying every side length does not give area. Area is the number of unit squares that cover the region.", value=W3[3], eedi="21658"),
         ],
         explanation="Area is the number of square units that cover a two-dimensional region, without any gaps or overlaps."),
], source="IM", source_note="IM glossary definition of area; IM learning target \"I can explain the meaning of area.\"")

# --- w4 (tile, why): gaps --------------------------------------------------------------------------------------------
W4 = ["There are gaps between the shapes, so they do not cover the plane without spaces.",
      "It uses two different shapes, and a tiling can use only one shape.",
      "It is a tiling: gaps are fine as long as the pattern repeats.",
      "Pentagons can never be part of a tiling."]
problem("im611w4", "Why isn't it a tiling?", [
    step("im611w4a", "This pattern of pentagons and squares has blank spaces between some of the shapes. Why is it not a tiling of the plane?",
         W4[0], ptype="MultipleChoice", skill=SKILL_TILE, track="why", tier=1, choices=W4,
         figure={"type": "tiling", "pattern": "D", "alt": "Pentagons and squares with blank spaces between some of the shapes."},
         pathway=[hint("im611w4a-h1", "A tiling covers a region with copies of the same shape or shapes so that there are no gaps or overlaps.", title="Rule")],
         misconceptions=[
             mis("answer", "A tiling can use more than one shape, like octagons and squares together. What matters is no gaps and no overlaps.", value=W4[1], source="IM"),
             mis("answer", "Repeating is not enough. To check a tiling, look for gaps and overlaps: a tiling has neither.", value=W4[2], eedi="16732"),
             mis("answer", "Some pentagons can tile the plane, like the pentagon pattern in the warm-up. This pattern fails because of its gaps.", value=W4[3], eedi="18508"),
         ],
         explanation="Tiling means covering the plane with copies of the same shape or shapes with no gaps or overlaps. This pattern leaves gaps, so it is not a tiling."),
], source="IM", source_note="IM 6.1.1 Warm-up 1.1 (Pattern D) and the tiling definition from its synthesis.")

# --- w5 (area, why): decompose and rearrange -------------------------------------------------------------------------
W5 = ["It is the same, because the same pieces cover the same amount of the plane.",
      "It is larger, because the new shape has a longer distance around it.",
      "It is larger, because there are now two pieces instead of one.",
      "It is smaller, because cutting takes away some of the area."]
problem("im611w5", "Cut and rearrange", [
    step("im611w5a", "A paper rectangle is cut into two pieces. The pieces are moved to make a new shape, with no gaps and no overlaps. How does the area of the new shape compare with the area of the rectangle?",
         W5[0], ptype="MultipleChoice", skill=SKILL_AREA, track="why", tier=2, choices=W5,
         pathway=[hint("im611w5a-h1", "Area is how much of the plane a region covers. Ask yourself: did any paper get added or removed?", title="Rule")],
         misconceptions=[
             mis("answer", "The distance around a shape can change when you rearrange it, but that is perimeter, not area. The same paper covers the same amount of the plane.", value=W5[1], eedi="25814"),
             mis("answer", "The number of pieces does not change the area: together they are still the same paper.", value=W5[2], source="IM"),
             mis("answer", "Cutting along a line does not remove any paper. The pieces still cover the same amount of the plane.", value=W5[3]),
         ],
         explanation="The area of a region does not change when the region is decomposed (cut) and rearranged, as long as there are no gaps or overlaps."),
], source="IM", source_note="IM 6.1.1 big idea: \"The area of a region does not change when the region is decomposed and rearranged.\"")

# --- w6 (area, why): units ----------------------------------------------------------------------------------------------
W6 = ["Because area counts how many 1-centimeter-by-1-centimeter squares cover the region.",
      "Because the shape has to be a square.",
      "Because you multiply the centimeters by 2.",
      "It doesn't matter: centimeters and square centimeters measure the same thing."]
problem("im611w6", "Square units", [
    step("im611w6a", "A region is covered exactly by squares that are 1 centimeter on each side. Why is its area measured in square centimeters, not centimeters?",
         W6[0], ptype="MultipleChoice", skill=SKILL_AREA, track="why", tier=2, choices=W6,
         pathway=[hint("im611w6a-h1", "Area counts units that cover a region. What kind of unit covers a region?", title="Rule")],
         misconceptions=[
             mis("answer", "Any shape can have its area measured in square centimeters. The unit is a square because we cover the region with unit squares.", value=W6[1]),
             mis("answer", "\"Square\" does not mean \"times 2\". A square centimeter is a square that is 1 cm by 1 cm.", value=W6[2], eedi="21571"),
             mis("answer", "Centimeters measure length; square centimeters measure area. They are different kinds of measurement.", value=W6[3], eedi="18372"),
         ],
         explanation="Area counts unit squares that cover a region. When each unit square is 1 cm by 1 cm, the unit of area is the square centimeter."),
], source="Math Mastery", source_note="Builds on the IM glossary: area is the number of square units that cover a region.")

# --- w7 (tile, why): IM practice problem 3 (select all) -----------------------------------------------------------------
W7 = {"A": "A: rows of rectangles lined up edge to edge",
      "B": "B: rows shifted over 1 unit, edge to edge",
      "C": "C: rectangles with spaces between them",
      "D": "D: rectangles that partly cover each other"}
problem("im611w7", "Tile or not?", [
    step("im611w7a", "Copies of a rectangle 3 units long and 2 units tall are placed in four ways. Which arrangements do NOT tile the plane? Select all that apply.",
         [W7["C"], W7["D"]], ptype="MultipleSelect", skill=SKILL_TILE, track="why", tier=2, choices=[W7[k] for k in "ABCD"],
         figure={"type": "rect-arrangements", "alt": "Four arrangements of copies of a 3-by-2 rectangle, labeled A, B, C and D, as described in the choices."},
         pathway=[hint("im611w7a-h1", "To check a tiling, look for two things: gaps and overlaps. A tiling has neither.", title="Rule")],
         misconceptions=[
             mis("selected", "Shifting the rows still leaves no gaps and no overlaps, so it is a tiling.", value=W7["B"], eedi="16732"),
             mis("selected", "Lining the rectangles up edge to edge leaves no gaps and no overlaps, so it is a tiling.", value=W7["A"], eedi="16732"),
             mis("missed", "Overlaps are not allowed in a tiling, so copies that partly cover each other do not tile the plane.", value=W7["D"], source="IM"),
             mis("missed", "Gaps are not allowed in a tiling, so copies with spaces between them do not tile the plane.", value=W7["C"], source="IM"),
             mis("onlyOne", "More than one arrangement breaks a rule. Check each one for gaps and for overlaps.", eedi="22128"),
         ],
         explanation="A and B tile the plane: no gaps and no overlaps. C leaves gaps and D has overlaps, so neither one is a tiling."),
], source="IM", source_note="IM 6.1.1 Practice Problem 3 (\"Use copies of the rectangle to show how a rectangle could tile / not tile the plane\"): drawing became choosing.")

# --- w8 (tile, why): compare in the same unit ------------------------------------------------------------------------
W8 = ["Write both in the same unit: the 32 rhombuses match 64 triangles, so compare 64 with 56.",
      "Compare 32 with 56: there are more triangles, so they cover more.",
      "Add 32 and 56, then compare the totals.",
      "Divide 56 by 3, because 3 triangles make a rhombus."]
problem("im611w8", "Compare in the same unit", [
    step("im611w8a", "Pattern A has 32 blue rhombuses and Pattern B has 56 green triangles. Two triangles match one rhombus. Which is the right way to compare the area they cover?",
         W8[0], ptype="MultipleChoice", skill=SKILL_TILE, track="why", tier=3, choices=W8,
         pathway=[hint("im611w8a-h1", "Counts of different shapes can't be compared directly. Change one of them into the other unit first.", title="Rule")],
         misconceptions=[
             mis("answer", "A triangle and a rhombus are different sizes, so their counts can't be compared directly. Do 2 triangles cover more of the plane than 1 rhombus?", value=W8[1], source="IM"),
             mis("answer", "Adding the counts mixes two different units. Change rhombuses into triangles (or triangles into rhombuses) first.", value=W8[2]),
             mis("answer", "3 triangles make a trapezoid. A rhombus is made of 2 triangles.", value=W8[3]),
         ],
         explanation="Change to the same unit first. 32 rhombuses match 32 × 2 = 64 triangles, which is more than 56 triangles. (Or divide the triangles by 2: 56 triangles match 28 rhombuses.)"),
], source="IM", source_note="IM 6.1.1 Activity 1.2 synthesis: compare the rhombuses in A with the triangles in B by dividing the triangle count by 2.")


# --- w9 (area, why): same squares, different shape (added in 8.1 so a Test has enough Why questions) -------------------
W9 = ["They have the same area, because each is covered by the same 6 unit squares with no gaps or overlaps.",
      "The long thin shape has more area, because it is longer.",
      "The rectangle has more area, because it is a neater shape.",
      "You can't tell without measuring the distance around each shape."]
problem("im611w9", "Same squares, new shape", [
    step("im611w9a", "Mai makes a 2-by-3 rectangle from 6 unit squares. Then she moves the same 6 squares into one long row. How do the areas compare?",
         W9[0], ptype="MultipleChoice", skill=SKILL_AREA, track="why", tier=1, choices=W9,
         pathway=[hint("im611w9a-h1", "Area counts the unit squares that cover a region. Did the number of squares change?", title="Rule")],
         misconceptions=[
             mis("answer", "Being longer doesn't add any squares. Count the unit squares in each shape.", value=W9[1]),
             mis("answer", "How neat a shape looks doesn't change its area. Both shapes use the same squares.", value=W9[2]),
             mis("answer", "The distance around is the perimeter. Area is the number of unit squares that cover the shape.", value=W9[3], source="IM"),
         ],
         explanation="Both shapes are covered by the same 6 unit squares with no gaps or overlaps, so both have an area of 6 square units. Rearranging doesn't change area."),
], source="Math Mastery", source_note="Builds on the IM 6.1.1 big idea that rearranging a region does not change its area.")

# --- w10 (area, why): partly covered squares ---------------------------------------------------------------------------
W10 = ["No. Area counts the whole region inside, so the squares in the middle count too.",
       "Yes. Area means the squares along the edge.",
       "Yes, as long as she counts the corner squares twice.",
       "No. She should count the edges of the squares instead."]
problem("im611w10", "Count only the edge?", [
    step("im611w10a", "A shape on grid paper is covered by unit squares. Elena finds its area by counting only the squares that touch the outline of the shape. Is that right?",
         W10[0], ptype="MultipleChoice", skill=SKILL_AREA, track="why", tier=2, choices=W10,
         pathway=[hint("im611w10a-h1", "Area is about covering the whole region, not just its border.", title="Rule")],
         misconceptions=[
             mis("answer", "The squares along the edge are only part of the region. Area counts every square that covers it.", value=W10[1]),
             mis("answer", "Counting a square twice would make the area too big, and the middle squares would still be missing.", value=W10[2]),
             mis("answer", "Counting edges measures length around the shape (perimeter), not area.", value=W10[3]),
         ],
         explanation="Area is the number of unit squares that cover the whole region, without gaps or overlaps. The squares inside count as well as the squares along the edge."),
], source="Math Mastery", source_note="Builds on the IM glossary: area is the number of square units that cover a region.")

# --- w11 (area, why): same perimeter, different area ---------------------------------------------------------------------
W11 = ["No. The first rectangle covers 16 square units and the second covers 7, so they have different areas.",
       "Yes. The same distance around always means the same area.",
       "Yes. Both are rectangles, so they cover the same amount of the plane.",
       "No. The second rectangle has more area because it is longer."]
problem("im611w11", "Same distance around", [
    step("im611w11a", "A 4-by-4 rectangle and a 7-by-1 rectangle each have a perimeter of 16 units. Do they have the same area?",
         W11[0], ptype="MultipleChoice", skill=SKILL_AREA, track="why", tier=3, choices=W11,
         pathway=[hint("im611w11a-h1", "Perimeter is the distance around; area is how many unit squares cover the inside. Count the unit squares in each one.", title="Rule")],
         misconceptions=[
             mis("answer", "Shapes with the same perimeter can cover different amounts of the plane. Count the unit squares inside each rectangle.", value=W11[1]),
             mis("answer", "Being the same kind of shape doesn't make two areas equal. Count the unit squares inside each one.", value=W11[2]),
             mis("answer", "A longer rectangle isn't always bigger. Count the unit squares inside each one.", value=W11[3]),
         ],
         explanation="The 4-by-4 rectangle is covered by 16 unit squares, and the 7-by-1 rectangle by 7. Same perimeter, different areas: area measures the inside, not the distance around."),
], source="Math Mastery", source_note="Contrasts area with perimeter, a common confusion (Eedi misconception family: area vs perimeter).")

# --- w12 (tile, why): equal counts, different area -----------------------------------------------------------------------
W12 = ["The trapezoids, because each trapezoid matches 3 triangles and each rhombus matches only 2.",
       "They cover the same amount, because there are 10 of each.",
       "The rhombuses, because a rhombus has 4 sides and a trapezoid also has 4 sides.",
       "You can't compare them, because they are different shapes."]
problem("im611w12", "Ten of each", [
    step("im611w12a", "One pattern uses 10 red trapezoids and another uses 10 blue rhombuses. Which covers more of the plane, and why?",
         W12[0], ptype="MultipleChoice", skill=SKILL_TILE, track="why", tier=2, choices=W12,
         pathway=[hint("im611w12a-h1", "Equal counts only mean equal area when the pieces are the same size. Write both in the same unit, such as green triangles.", title="Rule")],
         misconceptions=[
             mis("answer", "The counts are equal, but the pieces are different sizes. Write both in green triangles.", value=W12[1], source="IM"),
             mis("answer", "The number of sides doesn't tell you the area. Compare how many triangles match each piece.", value=W12[2]),
             mis("answer", "Different shapes can be compared once they are written in the same unit.", value=W12[3]),
         ],
         explanation="Write both in triangles: 10 trapezoids match 30 triangles and 10 rhombuses match 20 triangles, so the trapezoids cover more of the plane."),
], source="Math Mastery", source_note="Builds on IM 6.1.1 Activity 1.2 (compare areas by writing them in the same unit).")

# --- w13 (tile, why): two tilings of one region --------------------------------------------------------------------------
W13 = ["The region has the same area either way: 6 triangles cover exactly what 2 trapezoids cover.",
       "The 6 triangles cover more, because 6 is more than 2.",
       "The 2 trapezoids cover more, because they are bigger pieces.",
       "The area changes depending on which shapes you use to tile it."]
problem("im611w13", "One hexagon, two tilings", [
    step("im611w13a", "One yellow hexagon can be covered exactly by 6 green triangles, or exactly by 2 red trapezoids, with no gaps or overlaps. What does this tell you?",
         W13[0], ptype="MultipleChoice", skill=SKILL_TILE, track="why", tier=3, choices=W13,
         pathway=[hint("im611w13a-h1", "Both tilings cover the same region with no gaps and no overlaps. Does the region itself change?", title="Rule")],
         misconceptions=[
             mis("answer", "More pieces doesn't mean more area: the triangles are smaller. Both cover the same hexagon.", value=W13[1], source="IM"),
             mis("answer", "Bigger pieces just means fewer of them. Both tilings cover exactly the same hexagon.", value=W13[2]),
             mis("answer", "The area of a region doesn't depend on the shapes used to cover it, as long as there are no gaps or overlaps.", value=W13[3]),
         ],
         explanation="Both tilings cover exactly the same hexagon, so they cover the same area. That also shows 1 trapezoid matches 3 triangles."),
], source="Math Mastery", source_note="Builds on IM 6.1.1 Activity 1.2 (matching pattern blocks to compare areas).")


# ----------------------------------------------------------------------------------------------------------------
def write():
    if os.path.isdir(POOL):
        shutil.rmtree(POOL)
    index = []
    for p, steps in problems:
        pid = p["id"]
        pdir = os.path.join(POOL, pid)
        os.makedirs(pdir)
        step_ids = []
        for s, pathway in steps:
            sid = s["id"]
            sdir = os.path.join(pdir, "steps", sid)
            os.makedirs(os.path.join(sdir, "tutoring"))
            with open(os.path.join(sdir, f"{sid}.json"), "w") as f:
                json.dump(s, f, ensure_ascii=False, indent=2)
            with open(os.path.join(sdir, "tutoring", f"{sid}DefaultPathway.json"), "w") as f:
                json.dump(pathway, f, ensure_ascii=False, indent=2)
            step_ids.append(sid)
        with open(os.path.join(pdir, f"{pid}.json"), "w") as f:
            json.dump(p, f, ensure_ascii=False, indent=2)
        index.append({"id": pid, "steps": step_ids, "role": p["role"]})
    with open(os.path.join(ROOT, "index.json"), "w") as f:
        json.dump({"lessonId": "6.1.1", "problems": index}, f, ensure_ascii=False, indent=2)
    with open(os.path.join(ROOT, "skillModel.json"), "w") as f:
        json.dump(skill_model, f, ensure_ascii=False, indent=2)
    bkt = {k: {"probMastery": 0.10, "probTransit": 0.10, "probSlip": 0.10, "probGuess": 0.25, "probGuessTyped": 0.15}
           for k in (SKILL_TILE, SKILL_AREA)}
    with open(os.path.join(ROOT, "bktParams.json"), "w") as f:
        json.dump(bkt, f, ensure_ascii=False, indent=2)
    print(f"wrote {len(problems)} problems to {POOL}")


CREDIT_LINE = ("Course lessons are adapted from IM® 6–8 Math, originally developed by Open Up Resources and authored by "
               "Illustrative Mathematics®, and licensed under the Creative Commons Attribution 4.0 International License "
               "(CC BY 4.0), https://creativecommons.org/licenses/by/4.0/. Changes were made: lessons were rewritten for a "
               "phone, a short or full path was added, practice questions were regenerated, and questions were added. "
               "Math Mastery is not affiliated with, or endorsed by, Illustrative Mathematics or Open Up Resources.")

IM_NOTICE = ("IM 6–8 Math was originally developed by Open Up Resources and authored by Illustrative Mathematics®, and is "
             "copyright 2017-2019 by Open Up Resources. It is licensed under the Creative Commons Attribution 4.0 "
             "International License (CC BY 4.0). Adaptations and updates to IM 6–8 Math are copyright 2019 by Illustrative "
             "Mathematics, and are licensed under CC BY 4.0. The Illustrative Mathematics name and logo are not subject to "
             "the Creative Commons license.")


def text(t, source="IM", **kw):
    d = {"type": "text", "text": t, "source": source}
    d.update(kw)
    return d


def write_lesson():
    lesson = {
        "id": "6.1.1", "unitId": "6.1", "unitTitle": "Area and Surface Area", "number": 1, "title": "Tiling the Plane",
        "studentGoal": "Let’s look at tiling patterns and think about area.",
        "learningTargets": ["I can explain the meaning of area."],
        "learningGoals": [
            "Compare (orally) areas of the shapes that make up a geometric pattern.",
            "Comprehend that the word “area” (orally and in writing) refers to how much of the plane a shape covers.",
        ],
        "standards": {"buildingOn": ["3.G.A"], "buildingTowards": ["6.G.A.1"]},
        "skills": [SKILL_TILE, SKILL_AREA],
        "source": {"title": "IM 6–8 Math (first edition), Grade 6, Unit 1, Lesson 1: Tiling the Plane", "url": IM_URL,
                   "practiceUrl": IM_PRACTICE_URL, "license": "CC BY 4.0", "licenseUrl": "https://creativecommons.org/licenses/by/4.0/",
                   "notice": IM_NOTICE,
                   "changes": "Rewritten for a phone; short and full paths; diagrams redrawn; practice problems turned into gradable "
                              "questions (with IM's wording where possible); new questions, hints and feedback added. The 1.3 "
                              "cool-down and IM's answer keys are not used."},
        "check": {"how": 3, "why": 2},
        "sections": [
            {"id": "warmup", "title": "Warm-up: Which One Doesn’t Belong?", "paths": ["short", "full"], "minutes": 2, "blocks": [
                text("Look closely at the four patterns."),
                {"type": "figure", "figure": {"type": "tiling", "pattern": "ABCD",
                                              "alt": "Four patterns of tiles labeled A, B, C, and D. Pattern A is all blue tiles, pattern B is all yellow tiles, pattern C is a combination of blue and yellow tiles, and pattern D is a combination of blue tiles, yellow tiles, and blank spaces."}},
                {"type": "pick", "id": "warmup-pick", "prompt": "Which pattern doesn’t belong?", "source": "IM",
                 "choices": ["A", "B", "C", "D"],
                 "feedback": {
                     "A": "A could be the one: it is the only pattern made of pentagons that fit together with no spaces.",
                     "B": "B could be the one: it is the only pattern made entirely of four-sided tiles that meet at points like stars.",
                     "C": "C could be the one: it is the only pattern that uses octagons.",
                     "D": "D could be the one: it is the only pattern with blank spaces (gaps) between its shapes.",
                 },
                 "afterPick": "There is no single correct answer: each pattern has at least one reason it doesn’t belong."},
                text("Covering a two-dimensional region with copies of the same shape or shapes such that there are no gaps or overlaps is called tiling the plane. Patterns A, B, and C are examples of tiling. Pattern D is not, because it has gaps.",
                     revealAfter="warmup-pick"),
            ]},
            {"id": "explore", "title": "Explore: More Red, Green, or Blue?", "paths": ["full"], "minutes": 15, "blocks": [
                text("Here are two tiling patterns, A and B. Both are made of red trapezoids, blue rhombuses, and green triangles. Your job is to compare the amount of the plane covered by each shape.", source="IM"),
                {"type": "jsx", "page": "patterns.html", "height": 420,
                 "alt": "Interactive: Pattern A or Pattern B, each a figure made up of red trapezoids, blue rhombuses, and green triangles arranged into 8 hexagons. Buttons hide or show each color, outline one hexagon, and add loose shapes that you can drag and turn to place on top of the pattern."},
                text("Use the buttons to see or hide each color, and to outline one hexagon. Drag the loose shapes onto the pattern; turn them with the turn buttons.", source="Math Mastery"),
                {"type": "item", "problem": "im611e1"},
                {"type": "item", "problem": "im611e2"},
                {"type": "item", "problem": "im611e3"},
                text("If two figures can be placed one on top of the other so that they match up exactly, then they have the same area. Two green triangles match a blue rhombus, and three green triangles match a red trapezoid.", source="IM"),
                text("When we ask “Which type of shape covers more of the plane?” we are comparing the areas covered by the different shapes. To compare the rhombuses in Pattern A with the triangles in Pattern B, divide the number of triangles by 2, because 2 triangles have the same area as 1 rhombus.", source="IM"),
                {"type": "phet", "sim": "area-builder", "optional": True,
                 "text": "Optional: build shapes out of unit squares in PhET’s Area Builder and compare their areas."},
                {"type": "challenge", "title": "Are you ready for more?", "source": "IM",
                 "text": "On graph paper, create a tiling pattern so that:\n• The pattern has at least two different shapes.\n• The same amount of the plane is covered by each type of shape.",
                 "jsx": {"page": "grid.html", "height": 380,
                         "alt": "Interactive grid paper. Tap squares to color them; the counts of each color are shown so you can check that each color covers the same amount."}},
            ]},
            {"id": "keyidea", "title": "Key idea and rules", "paths": ["short", "full"], "minutes": 2, "blocks": [
                {"type": "keyIdea", "source": "Math Mastery",
                 "text": "Area is how much of the plane a shape covers. To compare areas, place shapes on top of each other to see if they match, or write each one in the same unit and compare the counts."},
                {"type": "rules", "rules": [
                    {"rule": "A tiling covers a region with copies of the same shape or shapes, with no gaps and no overlaps.",
                     "why": "A gap leaves part of the region uncovered, and an overlap covers part of it twice. Either way, the tiles would not show how much of the plane the region covers.",
                     "source": "IM"},
                    {"rule": "If two figures can be placed one on top of the other so that they match up exactly, then they have the same area.",
                     "why": "They cover exactly the same part of the plane, with nothing sticking out and nothing left uncovered.", "source": "IM"},
                    {"rule": "The area of a region does not change when the region is decomposed and rearranged.",
                     "why": "Cutting and moving pieces adds nothing and takes nothing away, so the pieces still cover the same amount of the plane.",
                     "source": "IM"},
                    {"rule": "Compare areas in the same unit, not by counting pieces.",
                     "why": "Pieces can be different sizes. 7 triangles cover less than 3 trapezoids, because each trapezoid matches 3 triangles.",
                     "source": "IM"},
                    {"rule": "Area is the number of square units that cover a two-dimensional region, without any gaps or overlaps.",
                     "why": "A square unit is what we count with, so area is measured in square units, like square centimeters.",
                     "source": "IM"},
                ]},
                {"type": "glossary", "terms": [
                    {"term": "area", "definition": "Area is the number of square units that cover a two-dimensional region, without any gaps or overlaps. For example, the area of region A is 8 square units. The area of the shaded region of B is ½ square unit.",
                     "figure": {"type": "glossary-area", "alt": "Region A is made of 8 unit squares. In B, half of one unit square is shaded."}, "source": "IM"},
                    {"term": "region", "definition": "A region is the space inside of a shape. Some examples of two-dimensional regions are inside a circle or inside a polygon. Some examples of three-dimensional regions are the inside of a cube or the inside of a sphere.", "source": "IM"},
                    {"term": "tiling the plane", "definition": "Covering a two-dimensional region with copies of the same shape or shapes such that there are no gaps or overlaps.", "source": "IM"},
                ]},
            ]},
            {"id": "check", "title": "Check", "paths": ["short", "full"], "minutes": 5, "blocks": [
                {"type": "check", "text": "Answer 5 questions: 3 about solving (How) and 2 about the rules (Why). Hints explain the rules; the answer stays hidden until you check."},
            ]},
            {"id": "wrapup", "title": "Wrap-up", "paths": ["full"], "minutes": 2, "blocks": [
                {"type": "reflect", "id": "wrapup-reflect", "source": "IM",
                 "prompt": "Draw two shapes that you know do not have the same area. How can you tell?",
                 "note": "Sketch on paper or in your head, then type or say your reason. This is not graded."},
            ]},
            {"id": "summary", "title": "Lesson summary", "paths": ["short", "full"], "minutes": 1, "blocks": [
                text("In this lesson, we learned about tiling the plane, which means covering a two-dimensional region with copies of the same shape or shapes such that there are no gaps or overlaps. Then, we compared tiling patterns and the shapes in them. In thinking about which patterns and shapes cover more of the plane, we have started to reason about area. We will continue this work, and to learn how to use mathematical tools strategically to help us do mathematics."),
            ]},
        ],
    }
    with open(os.path.join(ROOT, "lesson.json"), "w") as f:
        json.dump(lesson, f, ensure_ascii=False, indent=2)

    course = {
        "id": "im-g6", "schemaVersion": 2, "title": "Grade 6", "edition": "IM 6–8 Math (first edition)", "pilot": True,
        "units": [{"id": "6.1", "title": "Area and Surface Area", "lessons": [{"id": "6.1.1", "title": "Tiling the Plane", "path": "lessons/6.1.1"}]}],
        "skills": [
            {"id": SKILL_TILE, "title": "Tile and compare areas", "lesson": "6.1.1",
             "description": "Compare how much of the plane shapes cover, by matching them and by writing them in the same unit.",
             "eediConstructs": ["2361", "3104"]},
            {"id": SKILL_AREA, "title": "Explain what area means", "lesson": "6.1.1",
             "description": "Find and explain area as the number of square units that cover a region without gaps or overlaps.",
             "eediConstructs": ["2052", "2560", "2563", "2564", "2600"]},
        ],
        "misconceptions": "misconceptions/eedi_subset.json",
        "credit": CREDIT_LINE,
    }
    with open(os.path.join(os.path.dirname(os.path.dirname(ROOT)), "course.json"), "w") as f:
        json.dump(course, f, ensure_ascii=False, indent=2)


if __name__ == "__main__":
    write()
    write_lesson()
