import time


def run(req, check, st, multipart):
    T, T2, A = st["T"], st["T2"], st["A"]
    today = time.strftime("%Y-%m-%d")
    nextweek = time.strftime("%Y-%m-%d", time.localtime(time.time() + 6 * 86400))
    tomorrow = time.strftime("%Y-%m-%d", time.localtime(time.time() + 86400))

    s, topic = req("POST", "/teacher/activities/topics", {"category": "GRAMMAR", "title": "Present Perfect",
                                                          "description": "Have/has + particípio", "audience": "TEENS"}, T)
    check("S5 cria pasta", s == 201 and topic["category"] == "GRAMMAR", (s, topic))
    tid = topic["id"]
    s, kids = req("POST", "/teacher/activities/topics", {"category": "VOCABULARY", "title": "Wild Animals", "audience": "KIDS"}, T)
    s, b = req("POST", "/teacher/activities/topics", {"title": "sem aba"}, T)
    check("S5 pasta sem aba 400", s == 400, (s, b))

    def act(**kw):
        base = {"type": "EXPLANATION", "title": "Explicação", "status": "PUBLISHED"}
        base.update(kw)
        return req("POST", f"/teacher/activities/topics/{tid}/activities", base, T)

    s, expl = act(content="Usamos o present perfect para...")
    check("S5 cria explicação", s == 201 and expl["type"] == "EXPLANATION", (s, expl))
    s, video = act(type="VIDEO", title="Vídeo curto", externalUrl="https://youtu.be/dQw4w9WgXcQ")
    check("S5 vídeo com embed", s == 201 and video["embedUrl"] == "https://www.youtube.com/embed/dQw4w9WgXcQ", (s, video))
    s, b = act(type="WORDWALL_GAME", title="Jogo")
    check("S5 wordwall sem link 400", s == 400, (s, b))
    s, game = act(type="WORDWALL_GAME", title="Present Perfect - jogo", externalUrl="https://wordwall.net/resource/123/present-perfect")
    check("S5 cria jogo wordwall", s == 201, (s, game))
    s, b = act(type="VIDEO", title="x", externalUrl="javascript:alert(1)")
    check("S5 link inválido 400", s == 400, (s, b))
    s, writing = act(type="WRITING_EXERCISE", title="Present Perfect Exercise", instructions="Escreva 5 frases", points=20)
    s, notebook = act(type="NOTEBOOK_EXERCISE", title="Exercício no caderno", points=10, status="DRAFT")
    s, b = act(type="QUIZ", title="Quiz", weeklyReview=True)
    check("S5 revisão semanal sem datas 400", s == 400, (s, b))
    s, quiz = act(type="QUIZ", title="Quiz semanal", weeklyReview=True, availableAt=today, dueDate=nextweek, points=0)
    check("S5 cria quiz semanal", s == 201 and quiz["weeklyReview"] is True, (s, quiz))
    s, b = act(type="QUIZ", title="Quiz", availableAt=nextweek, dueDate=today)
    check("S5 prazo antes do início 400", s == 400, (s, b))
    s, locked = act(type="KNOWLEDGE_TEST", title="Teste futuro", availableAt=tomorrow, dueDate=nextweek)
    check("S5 atividade futura bloqueada", s == 201 and locked["locked"] is True, (s, locked))

    body, h = multipart({}, {"file": ("wild-animals-wordsearch.pdf", "application/pdf", b"%PDF-1.4 wordsearch")})
    s, f = req("POST", f"/teacher/activities/{expl['id']}/files", raw=body, token=T, headers=h)
    check("S5 anexa arquivo à atividade", s == 200, (s, f))
    body, h = multipart({}, {"file": ("x.pdf", "application/pdf", b"%PDF")})
    s, _ = req("POST", f"/teacher/activities/{expl['id']}/files", raw=body, token=T2, headers=h)
    check("S5 outro professor não anexa 403", s == 403, s)

    s, lst = req("GET", "/teacher/activities/topics?category=GRAMMAR", token=T)
    check("S5 lista pastas da aba", s == 200 and [t["title"] for t in lst] == ["Present Perfect"], (s, lst))
    s, det = req("GET", f"/teacher/activities/topics/{tid}", token=T)
    check("S5 professor vê rascunhos também", s == 200 and det["activityCount"] == 7, (s, det.get("activityCount")))
    s, _ = req("GET", f"/teacher/activities/topics/{tid}", token=T2)
    check("S5 outro professor não vê pasta 403", s == 403, s)
    s, _ = req("GET", "/teacher/activities/topics", token=A)
    check("S5 aluno em rota de professor 403", s == 403, s)

    s, lst = req("GET", "/student/activities/topics?category=GRAMMAR", token=A)
    check("S5 aluno vê pasta publicada", s == 200 and any(t["id"] == tid for t in lst), (s, lst))
    s, lst = req("GET", "/student/activities/topics?category=VOCABULARY", token=A)
    check("S5 pasta sem atividade publicada não aparece", all(t["id"] != kids["id"] for t in lst), lst)
    s, lst = req("GET", "/student/activities/topics", token=A)
    check("S5 lista sem filtro de aba", s == 200 and any(t["id"] == tid for t in lst), (s, lst))
    s, det = req("GET", f"/student/activities/topics/{tid}", token=A)
    check("S5 aluno não vê rascunho", s == 200 and det["activityCount"] == 6 and all(a["status"] == "PUBLISHED" for a in det["activities"]), (s, det.get("activityCount")))
    s, _ = req("GET", f"/student/activities/{notebook['id']}", token=A)
    check("S5 rascunho 404 para aluno", s == 404, s)
    s, d = req("GET", f"/student/activities/{expl['id']}", token=A)
    check("S5 aluno vê anexo da atividade", s == 200 and len(d["attachments"]) == 1, (s, d))
    s, data = req("GET", f"/files/{d['attachments'][0]['id']}", token=A)
    check("S5 aluno baixa anexo da atividade publicada", s == 200 and data.startswith(b"%PDF"), s)

    s, up = req("PUT", f"/teacher/activities/{notebook['id']}", {"type": "NOTEBOOK_EXERCISE", "title": "Exercício no caderno",
                                                                 "points": 10, "status": "PUBLISHED"}, T)
    check("S5 publica atividade", s == 200 and up["status"] == "PUBLISHED", (s, up))
    s, b = req("PUT", f"/teacher/activities/{notebook['id']}", {"type": "QUIZ", "title": "x"}, T)
    check("S5 não muda o tipo 400", s == 400, (s, b))

    st.update(topic=tid, expl=expl["id"], video=video["id"], game=game["id"], writing=writing["id"],
              notebook=notebook["id"], quiz=quiz["id"], locked=locked["id"], kids_topic=kids["id"])
