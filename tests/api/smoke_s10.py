def run(req, check, st, multipart):
    T2, A = st["T2"], st["A"]
    s, created = req("POST", "/teacher/activities/examples", token=T2)
    check("S10 cria pastas de exemplo", s == 200 and sorted(t["title"] for t in created) == ["Present Perfect", "Wild Animals"], (s, created))
    pp = [t for t in created if t["title"] == "Present Perfect"][0]
    check("S10 Present Perfect com 7 tipos", len({a["type"] for a in pp["activities"]}) == 7, [a["type"] for a in pp["activities"]])
    s, again = req("POST", "/teacher/activities/examples", token=T2)
    check("S10 exemplos não duplicam", s == 200 and again == [], (s, again))
    s, w = req("GET", "/student/activities/weekly", token=A)
    check("S10 quiz semanal de exemplo aparece para o aluno", any(a["title"] == "Quiz semanal: Present Perfect" for a in w["activities"]), [a["title"] for a in w["activities"]])
