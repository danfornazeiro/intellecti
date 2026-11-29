def run(req, check, st, multipart):
    T, T2, A, B = st["T"], st["T2"], st["A"], st["B"]
    quiz = st["quiz"]

    s, q1 = req("POST", f"/teacher/activities/{quiz}/questions", {"statement": "She ___ (finish) her homework.",
               "questionType": "MULTIPLE_CHOICE", "options": ["has finished", "have finished", "finished"],
               "correctAnswer": "has finished", "explanation": "She -> has", "points": 5}, T)
    check("S6 questão múltipla escolha", s == 201 and q1["options"] == ["has finished", "have finished", "finished"], (s, q1))
    s, b = req("POST", f"/teacher/activities/{quiz}/questions", {"statement": "x", "questionType": "MULTIPLE_CHOICE",
               "options": ["a", "b"], "correctAnswer": "c", "points": 1}, T)
    check("S6 resposta fora das alternativas 400", s == 400, (s, b))
    s, q2 = req("POST", f"/teacher/activities/{quiz}/questions", {"statement": "Present perfect usa have/has.",
               "questionType": "TRUE_FALSE", "correctAnswer": "verdadeiro", "points": 3}, T)
    check("S6 questão V/F normalizada", s == 201 and q2["correctAnswer"] == "true", (s, q2))
    s, q3 = req("POST", f"/teacher/activities/{quiz}/questions", {"statement": "Particípio de 'eat'?",
               "questionType": "SHORT_ANSWER", "correctAnswer": "eaten", "points": 2}, T)
    s, _ = req("POST", f"/teacher/activities/{st['writing']}/questions", {"statement": "x", "questionType": "SHORT_ANSWER",
               "correctAnswer": "x", "points": 1}, T)
    check("S6 questão em exercício de escrita 400", s == 400, s)
    s, _ = req("POST", f"/teacher/activities/{quiz}/questions", {"statement": "x", "questionType": "SHORT_ANSWER",
               "correctAnswer": "x", "points": 1}, T2)
    check("S6 outro professor não cria questão 403", s == 403, s)

    s, d = req("GET", f"/student/activities/{quiz}", token=A)
    check("S6 aluno vê questões sem gabarito", s == 200 and len(d["questions"]) == 3
          and all(q["correctAnswer"] is None for q in d["questions"]) and d["maxScore"] == 10, (s, d.get("maxScore")))

    answers = {"answers": [{"questionId": q1["id"], "answer": "has finished"},
                           {"questionId": q2["id"], "answer": "false"},
                           {"questionId": q3["id"], "answer": "Eaten"}]}
    s, sub = req("POST", f"/student/activities/{quiz}/quiz", answers, A)
    check("S6 quiz corrigido automaticamente", s == 200 and sub["status"] == "GRADED" and sub["score"] == 7 and sub["maxScore"] == 10, (s, sub))
    check("S6 resultado traz gabarito", all(a["correctAnswer"] for a in sub["answers"]), sub.get("answers"))
    answers["answers"][1]["answer"] = "true"
    s, sub = req("POST", f"/student/activities/{quiz}/quiz", answers, A)
    check("S6 quiz pode ser refeito", s == 200 and sub["score"] == 10, (s, sub))

    s, b = req("POST", f"/student/activities/{st['locked']}/quiz", answers, A)
    check("S6 atividade ainda bloqueada 400", s == 400, (s, b))

    # Exercício de escrita
    body, h = multipart({}, {})
    s, b = req("POST", f"/student/activities/{st['writing']}/submission", raw=body, token=A, headers=h)
    check("S6 escrita sem texto 400", s == 400, (s, b))
    body, h = multipart({"answerText": "I have visited Paris."}, {})
    s, w = req("POST", f"/student/activities/{st['writing']}/submission", raw=body, token=A, headers=h)
    check("S6 entrega de escrita aguarda correção", s == 200 and w["status"] == "SUBMITTED" and w["score"] is None, (s, w))

    # Exercício no caderno com foto
    body, h = multipart({}, {})
    s, b = req("POST", f"/student/activities/{st['notebook']}/submission", raw=body, token=A, headers=h)
    check("S6 caderno sem foto 400", s == 400, (s, b))
    body, h = multipart({"answerText": "segue a foto"}, {"files": ("caderno.jpg", "image/jpeg", b"\xff\xd8\xff fake jpg")})
    s, nb = req("POST", f"/student/activities/{st['notebook']}/submission", raw=body, token=A, headers=h)
    check("S6 entrega do caderno com foto", s == 200 and len(nb["attachments"]) == 1, (s, nb))
    photo = nb["attachments"][0]["id"]
    s, _ = req("GET", f"/files/{photo}", token=T)
    check("S6 professor vê a foto da entrega", s == 200, s)
    s, _ = req("GET", f"/files/{photo}", token=B)
    check("S6 outro aluno não vê a foto 403", s == 403, s)

    # Conclusão de vídeo / wordwall
    body, h = multipart({}, {})
    s, v = req("POST", f"/student/activities/{st['video']}/submission", raw=body, token=A, headers=h)
    check("S6 concluir vídeo", s == 200 and v["status"] == "GRADED", (s, v))

    # Correção pelo professor
    s, subs = req("GET", f"/teacher/activities/{st['writing']}/submissions", token=T)
    check("S6 professor lista entregas", s == 200 and len(subs) == 1 and subs[0]["answerText"] == "I have visited Paris.", (s, subs))
    s, b = req("PUT", f"/teacher/activities/submissions/{subs[0]['id']}/grade", {"score": 50, "feedback": "x"}, T)
    check("S6 nota acima do máximo 400", s == 400, (s, b))
    s, _ = req("PUT", f"/teacher/activities/submissions/{subs[0]['id']}/grade", {"score": 10}, T2)
    check("S6 outro professor não corrige 403", s == 403, s)
    s, g = req("PUT", f"/teacher/activities/submissions/{subs[0]['id']}/grade", {"score": 18, "feedback": "Muito bom!"}, T)
    check("S6 professor corrige", s == 200 and g["status"] == "GRADED" and g["score"] == 18, (s, g))
    body, h = multipart({"answerText": "nova"}, {})
    s, b = req("POST", f"/student/activities/{st['writing']}/submission", raw=body, token=A, headers=h)
    check("S6 não reenvia após correção 400", s == 400, (s, b))

    s, mine = req("GET", f"/student/activities/{st['writing']}/submission", token=A)
    check("S6 aluno vê nota e comentário", s == 200 and mine["score"] == 18 and mine["feedback"] == "Muito bom!", (s, mine))
    s, _ = req("GET", f"/student/activities/{st['game']}/submission", token=A)
    check("S6 sem entrega 204", s == 204, s)
    s, det = req("GET", f"/student/activities/topics/{st['topic']}", token=A)
    done = [a for a in det["activities"] if a["mySubmission"]]
    check("S6 pasta mostra entregas do aluno", len(done) == 4, [a["title"] for a in done])
