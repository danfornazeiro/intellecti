def run(req, check, st, multipart):
    T, T2, A, plan, day = st["T"], st["T2"], st["A"], st["plan"], st["day"]

    s, p = req("PUT", f"/lessons/study-plan/{plan}", {"title": "Present Perfect 2", "description": "nova", "studyPlanStatus": "PUBLISHED"}, T)
    check("S2 edita plano", s == 200 and p["title"] == "Present Perfect 2", (s, p))
    s, _ = req("PUT", f"/lessons/study-plan/{plan}", {"title": "x", "description": "x", "studyPlanStatus": "PUBLISHED"}, T2)
    check("S2 outro professor não edita 403", s == 403, s)

    s, _ = req("PUT", f"/lessons/day/{day}", {"number": 1, "title": "Dia 1 editado", "description": "d"}, T)
    check("S2 edita dia 204", s == 204, s)

    _, p = req("GET", f"/lessons/get-study-plans-by-id/{plan}", token=T)
    content_a = p["days"][0]["contents"][0]["id"]
    content_b = p["days"][0]["contents"][1]["id"]
    second_day = p["days"][1]["id"]
    check("S2 título do dia alterado", p["days"][0]["title"] == "Dia 1 editado", p["days"][0])

    s, _ = req("PUT", f"/lessons/content/{content_a}", {"title": "A2", "content": "novo texto", "orderIndex": 1}, T)
    check("S2 edita conteúdo 204", s == 204, s)

    q = {"statement": "Qual o particípio de go?", "correctAnswer": "gone", "explanation": "go-went-gone", "points": 10}
    s, b = req("PUT", f"/lessons/content/{content_a}/question", q, T)
    check("S2 cria questão", s == 200 and b["statement"] == q["statement"] and b["correctAnswer"] == "gone", (s, b))
    s, b = req("PUT", f"/lessons/content/{content_a}/question", {**q, "points": 5}, T)
    check("S2 substitui questão (mesmo id)", s == 200 and b["points"] == 5, (s, b))
    s, b = req("PUT", f"/lessons/content/{content_a}/question", {**q, "statement": ""}, T)
    check("S2 questão sem enunciado 400", s == 400, (s, b))
    s, _ = req("PUT", f"/lessons/content/{content_a}/question", q, T2)
    check("S2 outro professor não cria questão 403", s == 403, s)

    _, p = req("GET", f"/lessons/get-study-plans-by-id/{plan}", token=T)
    qa = p["days"][0]["contents"][0]["question"]
    check("S2 professor vê gabarito", qa and qa["correctAnswer"] == "gone", qa)

    _, op = req("GET", f"/assignment/open/{st['aid']}", token=A)
    qs = op["studyPlanResponseDTO"]["days"][0]["contents"][0]["question"]
    check("S2 aluno vê pergunta sem gabarito", qs and qs["statement"] and qs["correctAnswer"] is None and qs["explanation"] is None, qs)

    s, _ = req("DELETE", f"/lessons/content/{content_b}", token=T)
    check("S2 remove conteúdo 204", s == 204, s)
    s, _ = req("DELETE", f"/lessons/day/{second_day}", token=T)
    check("S2 remove dia 204", s == 204, s)
    _, p = req("GET", f"/lessons/get-study-plans-by-id/{plan}", token=T)
    check("S2 estrutura após remoções", len(p["days"]) == 1 and len(p["days"][0]["contents"]) == 1, p)
    st["content"] = content_a
