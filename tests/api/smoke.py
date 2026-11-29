"""Smoke test HTTP da API Intellecti. Uso: python smoke.py <base_url> [stage...]"""
import json, sys, time, uuid, urllib.request, urllib.error

BASE = sys.argv[1] if len(sys.argv) > 1 else "http://localhost:18080/api"
STAGES = set(sys.argv[2:])
failures = []


def req(method, path, body=None, token=None, raw=None, headers=None):
    data = None
    h = dict(headers or {})
    if body is not None:
        data = json.dumps(body).encode()
        h["Content-Type"] = "application/json"
    if raw is not None:
        data = raw
    if token:
        h["Authorization"] = "Bearer " + token
    r = urllib.request.Request(BASE + path, data=data, method=method, headers=h)
    try:
        with urllib.request.urlopen(r) as resp:
            txt = resp.read()
            ctype = resp.headers.get("Content-Type", "")
            if "json" in ctype and txt:
                return resp.status, json.loads(txt)
            return resp.status, txt
    except urllib.error.HTTPError as e:
        txt = e.read()
        try:
            return e.code, json.loads(txt)
        except Exception:
            return e.code, txt


def check(name, cond, detail=""):
    print(("PASS " if cond else "FAIL ") + name + ("" if cond else f"  -> {detail}"))
    if not cond:
        failures.append(name)


def wait_up():
    for _ in range(120):
        try:
            urllib.request.urlopen(BASE.replace("/api", "") + "/v3/api-docs", timeout=2)
            return
        except urllib.error.HTTPError:
            return
        except Exception:
            time.sleep(1)
    raise SystemExit("API não subiu")


def multipart(fields, files):
    boundary = "----smoke" + uuid.uuid4().hex
    out = b""
    for k, v in fields.items():
        out += f"--{boundary}\r\nContent-Disposition: form-data; name=\"{k}\"\r\n\r\n{v}\r\n".encode()
    for k, (fname, ctype, content) in files.items():
        out += (f"--{boundary}\r\nContent-Disposition: form-data; name=\"{k}\"; filename=\"{fname}\"\r\n"
                f"Content-Type: {ctype}\r\n\r\n").encode() + content + b"\r\n"
    out += f"--{boundary}--\r\n".encode()
    return out, {"Content-Type": f"multipart/form-data; boundary={boundary}"}


wait_up()
sfx = uuid.uuid4().hex[:6]
pwd = "Senha@123"

# ---------- Contas ----------
s, b = req("POST", "/auth/register/teacher", {"username": f"prof{sfx}", "email": f"prof{sfx}@x.com", "password": pwd})
check("cadastro professor 201", s == 201, (s, b))
s, b = req("POST", "/auth/register/teacher", {"username": f"prof2{sfx}", "email": f"prof2{sfx}@x.com", "password": pwd})
s, b = req("POST", "/auth/register/teacher", {"username": f"prof{sfx}", "email": f"outro{sfx}@x.com", "password": pwd})
check("username duplicado 409", s == 409, (s, b))
s, b = req("POST", "/auth/register/teacher", {"username": f"x{sfx}", "email": f"PROF{sfx}@x.com", "password": pwd})
check("email duplicado 409", s == 409, (s, b))
s, b = req("POST", "/auth/register/student", {"firstName": "Ana", "lastName": "Silva", "username": f"ana{sfx}",
                                              "email": f"ana{sfx}@x.com", "password": "fraca123"})
check("senha fraca 400", s == 400, (s, b))
for n in ("ana", "bia"):
    s, b = req("POST", "/auth/register/student", {"firstName": n.title(), "lastName": "Silva", "username": f"{n}{sfx}",
                                                  "email": f"{n}{sfx}@x.com", "password": pwd})
    check(f"cadastro aluno {n} 201", s == 201, (s, b))

s, b = req("POST", "/auth/login", {"username": f"prof{sfx}", "password": "errada@123"})
check("login senha errada 401", s == 401, (s, b))
_, b = req("POST", "/auth/login", {"username": f"prof{sfx}", "password": pwd}); T = b["token"]
check("login devolve role", b.get("role") == "ROLE_TEACHER", b)
_, b = req("POST", "/auth/login", {"username": f"prof2{sfx}", "password": pwd}); T2 = b["token"]
_, b = req("POST", "/auth/login", {"username": f"ana{sfx}", "password": pwd}); A = b["token"]
_, b = req("POST", "/auth/login", {"username": f"bia{sfx}", "password": pwd}); B = b["token"]

s, b = req("GET", "/me/student", token=A)
check("streak 1 após login", s == 200 and b["streak"] == 1 and len(b["loggedDays"]) == 1, (s, b))
s, _ = req("GET", "/lessons/get-my-lessons")
check("sem token 401", s == 401, s)
s, _ = req("GET", "/lessons/get-my-lessons", token=A)
check("aluno em rota de professor 403", s == 403, s)
s, _ = req("GET", "/student-assignment/get-my-assignment", token=T)
check("professor em rota de aluno 403", s == 403, s)

# ---------- Planos ----------
s, plan = req("POST", "/lessons/createStudyPlan", {"title": "Present Perfect", "description": "Plano", "studyPlanStatus": "DRAFT"}, T)
plan = plan.decode().strip('"') if isinstance(plan, bytes) else plan
check("cria plano", s == 200, (s, plan))
s, b = req("POST", "/lessons/createStudyPlan", {"title": "", "description": "x", "studyPlanStatus": "DRAFT"}, T)
check("plano sem título 400", s == 400, (s, b))
_, d2 = req("POST", f"/lessons/study-plan/{plan}/add-day", {"number": 2, "title": "Dia 2", "description": "d"}, T)
_, d1 = req("POST", f"/lessons/study-plan/{plan}/add-day", {"number": 1, "title": "Dia 1", "description": "d"}, T)
d1 = d1.decode().strip('"') if isinstance(d1, bytes) else d1
s, _ = req("POST", f"/lessons/study-plan/{plan}/add-day", {"number": 3, "title": "x", "description": "d"}, T2)
check("outro professor não adiciona dia 403", s == 403, s)
for i, t in [(2, "B"), (1, "A")]:
    s, c = req("POST", f"/lessons/study-plan/{d1}/add-content", {"title": t, "content": "texto " + t, "orderIndex": i}, T)
check("adiciona conteúdo", s == 200, s)
s, p = req("GET", f"/lessons/get-study-plans-by-id/{plan}", token=T)
check("dias ordenados", [d["number"] for d in p["days"]] == [1, 2], p)
check("conteúdos ordenados", [c["title"] for c in p["days"][0]["contents"]] == ["A", "B"], p)
s, _ = req("GET", f"/lessons/get-study-plans-by-id/{plan}", token=T2)
check("outro professor não vê plano 403", s == 403, s)
_, lst = req("GET", "/lessons/get-all-study-plans", token=T2)
check("get-all só traz os próprios", all(x["id"] != plan for x in lst), lst)
_, cnt = req("GET", "/lessons/count-my-lessons", token=T)
check("contagem", int(cnt) == 1, cnt)

# ---------- Atribuições ----------
_, students = req("GET", "/student/get-all", token=T)
ids = [x["id"] for x in students if x["username"] in (f"ana{sfx}", f"bia{sfx}")]
today = time.strftime("%d/%m/%Y")
future = time.strftime("%d/%m/%Y", time.localtime(time.time() + 7 * 86400))
body = {"studyPlanId": plan, "availableAt": today, "dueDate": future, "students": ids}
s, b = req("POST", "/assignment/create", body, T)
check("rascunho não pode ser atribuído 400", s == 400, (s, b))
s, _ = req("PATCH", f"/lessons/study-plan/{plan}/publish", token=T)
check("publica", s == 200, s)
s, b = req("POST", "/assignment/create", {**body, "dueDate": "01/01/2020"}, T)
check("prazo anterior ao início 400", s == 400, (s, b))
s, b = req("POST", "/assignment/create", body, T2)
check("atribuir plano alheio 403", s == 403, (s, b))
s, asg = req("POST", "/assignment/create", body, T)
check("cria atribuição", s == 200, (s, asg))
_, mine = req("GET", "/student-assignment/get-my-assignment", token=A)
check("aluno vê atribuição", len(mine) == 1 and mine[0]["percentage"] == 0, mine)
aid = mine[0]["id"]
_, bia = req("GET", "/student-assignment/get-my-assignment", token=B)
s, op = req("GET", f"/assignment/open/{aid}", token=A)
check("aluno abre atribuição", s == 200 and op["studyPlanResponseDTO"]["title"] == "Present Perfect", (s, op))
s, _ = req("GET", f"/assignment/open/{aid}", token=B)
check("aluno não abre atribuição de outro 403", s == 403, s)
s, b = req("GET", f"/assignment/open/{uuid.uuid4()}", token=A)
check("atribuição inexistente 404", s == 404, (s, b))

STATE = dict(T=T, T2=T2, A=A, B=B, plan=plan, day=d1, aid=aid, bia_aid=bia[0]["id"], sfx=sfx)

# ---------- Etapas das sprints seguintes ----------
import importlib.util, os
here = os.path.dirname(os.path.abspath(__file__))
for stage in sorted(STAGES):
    spec = importlib.util.spec_from_file_location(stage, os.path.join(here, f"smoke_{stage}.py"))
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    mod.run(req, check, STATE, multipart)

s, _ = req("DELETE", f"/lessons/delete/{plan}", token=T2)
check("outro professor não exclui 403", s == 403, s)
s, _ = req("DELETE", f"/lessons/delete/{plan}", token=T)
check("exclui plano com atribuições 204", s == 204, s)
_, mine = req("GET", "/student-assignment/get-my-assignment", token=A)
check("atribuição removida em cascata", mine == [], mine)

print("\nRESULTADO:", "OK" if not failures else f"{len(failures)} FALHA(S): {failures}")
sys.exit(1 if failures else 0)
