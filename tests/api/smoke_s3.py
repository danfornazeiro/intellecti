def run(req, check, st, multipart):
    T, T2, A, B, aid, content = st["T"], st["T2"], st["A"], st["B"], st["aid"], st["content"]

    s, p = req("GET", f"/student-assignment/{aid}/progress", token=A)
    check("S3 progresso inicial 0", s == 200 and p["percentage"] == 0 and p["totalContents"] == 1, (s, p))

    s, r = req("POST", f"/student-assignment/{aid}/contents/{content}/answer", {"answer": "went"}, A)
    check("S3 resposta errada", s == 200 and r["correct"] is False and r["pointsEarned"] == 0 and r["correctAnswer"] == "gone", (s, r))
    check("S3 responder conclui conteúdo", r["progress"]["percentage"] == 100 and r["progress"]["completed"] is True, r)

    s, r = req("POST", f"/student-assignment/{aid}/contents/{content}/answer", {"answer": " Gone. "}, A)
    check("S3 resposta certa soma pontos", s == 200 and r["correct"] and r["pointsEarned"] == 5 and r["progress"]["points"] == 5, (s, r))

    s, r = req("DELETE", f"/student-assignment/{aid}/contents/{content}/complete", token=A)
    check("S3 desmarcar volta a 0%", s == 200 and r["percentage"] == 0 and r["completed"] is False, (s, r))
    s, r = req("POST", f"/student-assignment/{aid}/contents/{content}/complete", token=A)
    check("S3 marcar volta a 100%", s == 200 and r["percentage"] == 100, (s, r))

    s, _ = req("POST", f"/student-assignment/{aid}/contents/{content}/complete", token=B)
    check("S3 outro aluno não altera progresso 403", s == 403, s)

    _, mine = req("GET", "/student-assignment/get-my-assignment", token=A)
    check("S3 lista mostra 100% e nota", mine[0]["percentage"] == 100 and mine[0]["completed"] and mine[0]["grade"] == 5, mine)

    _, op = req("GET", f"/assignment/open/{aid}", token=A)
    check("S3 abrir traz progresso", op["progress"]["completedContents"] == 1 and op["dueDate"], op.get("progress"))

    _, asgs = req("GET", "/assignment/get-all", token=T)
    asg_id = asgs[0]["id"]
    s, rows = req("GET", f"/assignment/{asg_id}/progress", token=T)
    ana = [r for r in rows if r["username"].startswith("ana")]
    check("S3 professor vê progresso dos alunos", s == 200 and len(rows) == 2 and ana[0]["percentage"] == 100, (s, rows))
    s, _ = req("GET", f"/assignment/{asg_id}/progress", token=T2)
    check("S3 outro professor não vê progresso 403", s == 403, s)
    s, _ = req("GET", f"/assignment/{asg_id}/progress", token=A)
    check("S3 aluno não vê progresso da turma 403", s == 403, s)
