import time


def run(req, check, st, multipart):
    T, A, B = st["T"], st["A"], st["B"]

    s, w = req("GET", "/student/activities/weekly", token=A)
    ids = [a["id"] for a in w["activities"]]
    check("S7 revisão semanal lista o quiz", s == 200 and st["quiz"] in ids, (s, w))
    check("S7 semana de segunda a domingo", s == 200 and time.strptime(w["weekStart"], "%Y-%m-%d").tm_wday == 0, w.get("weekStart"))
    check("S7 pontos ganhos na semana", w["earnedPoints"] >= 10 and w["totalPoints"] >= 10, w)
    check("S7 semanal sem gabarito para aluno", all(q["correctAnswer"] is None for a in w["activities"] for q in a["questions"]), "")
    s, w2 = req("GET", "/student/activities/weekly?date=2020-01-01", token=A)
    check("S7 semana antiga vazia", s == 200 and w2["activities"] == [], w2)

    s, p = req("GET", "/student/activities/points", token=A)
    check("S7 pontos do aluno (atividades + atribuição)", s == 200 and p["activityPoints"] == 28
          and p["assignmentPoints"] == 5 and p["totalPoints"] == 33 and p["weeklyReviewPoints"] == 10, (s, p))
    s, pb = req("GET", "/student/activities/points", token=B)
    check("S7 aluno sem pontos", s == 200 and pb["totalPoints"] == 0 and pb["rank"] > p["rank"], (s, pb))

    s, r = req("GET", "/student/activities/ranking", token=A)
    check("S7 ranking para alunos (top 10, sem sobrenome)", s == 200 and len(r) <= 10 and all(x["lastName"] is None for x in r), (s, r[:2]))
    s, r = req("GET", "/teacher/activities/ranking", token=T)
    check("S7 ranking do professor ordenado", s == 200 and r == sorted(r, key=lambda x: -x["totalPoints"]), s)
    s, tw = req("GET", "/teacher/activities/weekly", token=T)
    check("S7 professor vê revisão semanal com entregas", s == 200 and any(x["activity"]["id"] == st["quiz"] and x["submissions"] == 1 for x in tw), (s, tw))
    s, _ = req("GET", "/teacher/activities/ranking", token=A)
    check("S7 aluno não acessa ranking do professor 403", s == 403, s)
