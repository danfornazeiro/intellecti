def run(req, check, st, multipart):
    T, T2, A, content, sfx = st["T"], st["T2"], st["A"], st["content"], st["sfx"]
    pdf = b"%PDF-1.4\n% teste intellecti\n" + bytes(range(256)) * 20

    body, h = multipart({}, {"file": ("Present Perfect - resumo.pdf", "application/pdf", pdf)})
    s, f = req("POST", f"/lessons/content/{content}/files", raw=body, token=T, headers=h)
    check("S4 professor anexa PDF", s == 200 and f["name"] == "Present Perfect - resumo.pdf" and f["size"] == len(pdf), (s, f))
    fid = f["id"]

    body, h = multipart({}, {"file": ("virus.exe", "application/octet-stream", b"MZ")})
    s, b = req("POST", f"/lessons/content/{content}/files", raw=body, token=T, headers=h)
    check("S4 extensão proibida 400", s == 400, (s, b))

    body, h = multipart({}, {"file": ("grande.pdf", "application/pdf", b"0" * (11 * 1024 * 1024))})
    s, b = req("POST", f"/lessons/content/{content}/files", raw=body, token=T, headers=h)
    check("S4 arquivo acima do limite 413", s == 413, (s, b))

    body, h = multipart({}, {"file": ("x.pdf", "application/pdf", pdf)})
    s, _ = req("POST", f"/lessons/content/{content}/files", raw=body, token=T2, headers=h)
    check("S4 outro professor não anexa 403", s == 403, s)

    s, lst = req("GET", f"/lessons/content/{content}/files", token=T)
    check("S4 lista anexos", s == 200 and len(lst) == 1, (s, lst))

    _, op = req("GET", f"/assignment/open/{st['aid']}", token=A)
    atts = op["studyPlanResponseDTO"]["days"][0]["contents"][0]["attachments"]
    check("S4 aluno vê anexo no plano", len(atts) == 1 and atts[0]["downloadUrl"] == f"/api/files/{fid}", atts)

    s, data = req("GET", f"/files/{fid}", token=A)
    check("S4 aluno atribuído baixa o arquivo", s == 200 and data == pdf, (s, len(data) if isinstance(data, bytes) else data))

    pwd = "Senha@123"
    req("POST", "/auth/register/student", {"firstName": "Caio", "lastName": "S", "username": f"caio{sfx}",
                                           "email": f"caio{sfx}@x.com", "password": pwd})
    _, b = req("POST", "/auth/login", {"username": f"caio{sfx}", "password": pwd})
    C = b["token"]
    st["C"] = C
    s, _ = req("GET", f"/files/{fid}", token=C)
    check("S4 aluno sem atribuição não baixa 403", s == 403, s)
    s, _ = req("GET", f"/files/{fid}", token=T2)
    check("S4 outro professor não baixa 403", s == 403, s)
    s, _ = req("GET", f"/files/{fid}")
    check("S4 sem token 401", s == 401, s)

    s, _ = req("DELETE", f"/files/{fid}", token=A)
    check("S4 aluno não remove anexo do professor 403", s == 403, s)
    s, _ = req("DELETE", f"/files/{fid}", token=T)
    check("S4 professor remove anexo 204", s == 204, s)
    s, _ = req("GET", f"/files/{fid}", token=T)
    check("S4 arquivo removido 404", s == 404, s)
