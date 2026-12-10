"""M3 driver, View track. Usage: python3 mutate.py [baseline|run] [filter]
Applies one mutation at a time, runs lint (which compiles), then the one test
that shows the mistake, records the result in results.tsv, and restores the file."""
import os, re, subprocess, sys, json, time
ROOT = '/Users/ahmednobi/work/android-reuse-bench'
OUT = os.environ.get('M3_OUT', '/tmp/m3')
MOD = {'a': 'a-templates', 'b': 'b-extensions', 'c': 'c-composition', 'd': 'd-mixins'}
def src(v, f): return f'compose/{MOD[v]}/src/main/kotlin/io/github/kotplat/reusebench/compose/{v}/{f}'

def block(s, marker):
    """Span of the statement starting at the line containing marker, through its matching brace."""
    i = s.index(marker); start = s.rfind('\n', 0, i) + 1
    depth = 0; j = i; opened = False
    while j < len(s):
        c = s[j]
        if c == '{': depth += 1; opened = True
        elif c == '}':
            depth -= 1
            if opened and depth == 0: break
        j += 1
    end = s.index('\n', j) + 1
    return start, end

def drop_line(text):
    def f(s):
        assert s.count(text) == 1, text; return s.replace(text, '')
    return f
def replace(old, new):
    def f(s):
        assert s.count(old) == 1, old; return s.replace(old, new)
    return f
def drop_block(marker, until=None):
    def f(s):
        if until:  # a call chain ending at `until`
            a = s.rfind('\n', 0, s.index(marker)) + 1; b = s.index(until, a); b = s.index('\n', b) + 1
        else: a, b = block(s, marker)
        return s[:a] + s[b:]
    return f
def unsafe_collect(header, new_header):
    """`X.collectOnStarted(...) { state ->` → `lifecycleScope.launch { viewModel.uiState.collect { state ->` and close it."""
    def f(s):
        a, b = block(s, header)
        body = s[a:b].replace(header, new_header, 1)
        close = body.rstrip('\n'); k = close.rfind('}'); body = close[:k] + '} }' + close[k+1:] + '\n'
        return s[:a] + body + s[b:]
    return f
def add_imports(*imps):
    def f(s):
        for imp in imps:
            line = 'import ' + imp
            if line in s: continue
            lines = s.split('\n'); idx = [i for i, l in enumerate(lines) if l.startswith('import ')]
            pos = next((i for i in idx if lines[i] > line), idx[-1] + 1); lines.insert(pos, line); s = '\n'.join(lines)
        return s
    return f

def replace_all(old, new):
    def f(s):
        assert old in s, old; return s.replace(old, new)
    return f
T = dict(show='cardDetailsShowsTheBalance', stopped='noCollectorWhileStopped', error='errorAppears',
         rotation='errorIsNotShownAgainAfterRotation', loading='loadingIsShownWhileLoading',
         opened='cardDetailsLogsScreenOpenedOnce', stuck='loadingGoesAwayAfterTheDataArrives')
S = 'screens/CardDetailsScreen.kt'; VM = 'screens/CardDetailsViewModel.kt'; MA = 'MainActivity.kt'
LE = 'androidx.compose.runtime.LaunchedEffect'
SPLASH_OLD = '        installSplashScreen()\n        super.onCreate(savedInstanceState)\n'
SPLASH_NEW = '        super.onCreate(savedInstanceState)\n        installSplashScreen()\n'
B_ERR = '    snackbar.ErrorEffect(state.errorMessage, onShown = viewModel::errorShown)\n'
C_ERR = '    ErrorSnackbarEffect(status.errorMessage, snackbar, onShown = viewModel::errorShown)\n'
D_ERR = '        ErrorSnackbarEffect(status.errorMessage, snackbar, onShown = viewModel::errorShown)\n'
M = [
 # K1 collect without lifecycle awareness (A: no step)
 *[('K1',v,S,[replace_all('collectAsStateWithLifecycle()','collectAsState()'), add_imports('androidx.compose.runtime.collectAsState')],'stopped') for v in 'bcd'],
 # K2 forget to show errors (A: no step)
 ('K2','b',S,[drop_line(B_ERR)],'error'), ('K2','c',S,[drop_line(C_ERR)],'error'), ('K2','d',S,[drop_line(D_ERR)],'error'),
 # K3 forget to mark the error as shown (A: no step)
 ('K3','b',S,[replace('snackbar.ErrorEffect(state.errorMessage, onShown = viewModel::errorShown)','snackbar.ErrorEffect(state.errorMessage)')],'rotation'),
 ('K3','c',S,[replace('ErrorSnackbarEffect(status.errorMessage, snackbar, onShown = viewModel::errorShown)','ErrorSnackbarEffect(status.errorMessage, snackbar)')],'rotation'),
 ('K3','d',S,[replace('ErrorSnackbarEffect(status.errorMessage, snackbar, onShown = viewModel::errorShown)','ErrorSnackbarEffect(status.errorMessage, snackbar)')],'rotation'),
 # K4 forget the loading indicator (A: no step)
 ('K4','b',S,[drop_line('            LoadingIndicator(state.isLoading)\n')],'loading'),
 ('K4','c',S,[replace('LoadingBox(status.isLoading, Modifier.padding(padding)) {','Box(Modifier.padding(padding).fillMaxSize()) {'), add_imports('androidx.compose.foundation.layout.Box','androidx.compose.foundation.layout.fillMaxSize')],'loading'),
 ('K4','d',S,[drop_line('                LoadingIndicator(status.isLoading)\n')],'loading'),
 # K5 forget "screen opened"
 ('K5','a',VM,[replace('(CardDetailsState(), analytics, "card_details")','(CardDetailsState())')],'opened'),
 ('K5','b',VM,[drop_line('        analytics.screenOpened("card_details")\n')],'opened'),
 ('K5','c',S,[drop_line('    TrackScreenOpened("card_details")\n')],'opened'),
 ('K5','d',VM,[drop_line('        trackOpened()\n')],'opened'),
 # K6 the screen writes loading state itself once the card has arrived
 ('K6','a',S,[replace('    ) { state ->\n        state.card?.let { CardDetailsContent(it) }','    ) { state ->\n        LaunchedEffect(state.card) { if (state.card != null) viewModel.uiState.value = state.copy(isLoading = true) }\n        state.card?.let { CardDetailsContent(it) }') if False else
              replace('{ state ->\n        state.card?.let { CardDetailsContent(it) }','{ state ->\n        LaunchedEffect(state.card) { if (state.card != null) viewModel.uiState.value = state.copy(isLoading = true) }\n        state.card?.let { CardDetailsContent(it) }'), add_imports(LE)],'stuck'),
 ('K6','b',S,[replace(B_ERR, B_ERR + '    LaunchedEffect(state.card) { if (state.card != null) viewModel.uiState.value = state.copy(isLoading = true) }\n'), add_imports(LE)],'stuck'),
 ('K6','c',S,[replace(C_ERR, C_ERR + '    LaunchedEffect(card) { if (card != null) viewModel.status.value = Status(isLoading = true) }\n'), add_imports(LE,'io.github.kotplat.reusebench.compose.c.reuse.Status')],'stuck'),
 ('K6','d',S,[replace(D_ERR, D_ERR + '        LaunchedEffect(card) { if (card != null) viewModel.statusFlow.value = Status(isLoading = true) }\n'), add_imports(LE,'io.github.kotplat.reusebench.compose.d.reuse.Status')],'stuck'),
 # K7 forget to provide LocalAnalytics (C only)
 ('K7','c',MA,[replace('            CompositionLocalProvider(LocalAnalytics provides analytics) {\n                BenchTheme { BenchNavHost() }\n            }','            BenchTheme { BenchNavHost() }')],'show'),
 # K8 splash after super.onCreate
 *[('K8',v,MA,[replace(SPLASH_OLD,SPLASH_NEW)],'show') for v in 'abcd'],
]

def gradle(*args, log):
    with open(log, 'w') as fh:
        return subprocess.run(['./gradlew', '--max-workers=2', '-q', *args], cwd=ROOT, stdout=fh, stderr=subprocess.STDOUT).returncode

def lint_issues(v):
    p = f'{ROOT}/compose/{MOD[v]}/build/reports/lint-results-debug.xml'
    s = open(p).read()
    out = []
    for m in re.finditer(r'<issue\s+id="([^"]+)"[^>]*?message="([^"]*)"(.*?)</issue>', s, re.S):
        loc = re.search(r'file="([^"]+)"(?:\s+line="(\d+)")?', m.group(3))
        out.append((m.group(1), os.path.basename(loc.group(1)) if loc else '', m.group(2)))
    return out

def run_test(v, test, log):
    cls = f'io.github.kotplat.reusebench.compose.{v}.SafetyTest#{T[test]}'
    code = gradle(f':compose:{MOD[v]}:connectedDebugAndroidTest', f'-Pandroid.testInstrumentationRunnerArguments.class={cls}', log=log)
    text = open(log).read()
    if code == 0: return 'pass', ''
    if re.search(r'Process crashed|crashed', text, re.I): kind = 'crash'
    elif re.search(r'^java\.lang\.\w+Exception: java\.lang\.\w+Exception', text, re.M): kind = 'crash'  # thrown from composition
    else: kind = 'fail'
    xml = sorted([os.path.join(dp, f) for dp, _, fs in os.walk(f'{ROOT}/compose/{MOD[v]}/build/outputs/androidTest-results') for f in fs if f.endswith('.xml')], key=os.path.getmtime)
    detail = ''
    if xml:
        x = open(xml[-1]).read(); m = re.search(r'<failure[^>]*>(.*?)(\n\s*at |</failure>)', x, re.S)
        if m: detail = m.group(1).strip().replace('&quot;', '"').replace('&lt;','<').replace('&gt;','>')[:300]
        if 'Process crashed' in x or 'crash' in x.lower(): kind = 'crash'
    return kind, detail

def main():
    mode = sys.argv[1]; flt = sys.argv[2] if len(sys.argv) > 2 else ''
    if mode == 'baseline':
        base = {}
        for v in 'abcd':
            gradle(f':compose:{MOD[v]}:lintDebug', log=f'{OUT}/clint-base-{v}.log'); base[v] = lint_issues(v)
            print(v, len(base[v]), 'baseline lint issues', flush=True)
        json.dump(base, open(f'{OUT}/clint-base.json', 'w'), indent=1); return
    base = {k: [tuple(x) for x in vals] for k, vals in json.load(open(f'{OUT}/clint-base.json')).items()}
    res = open(f'{OUT}/cresults.tsv', 'a')
    for vid, v, f, edits, test in M:
        key = f'{vid}{v}'
        if flt and not key.startswith(flt) and vid != flt: continue
        path = f'{ROOT}/{src(v, f)}'; orig = open(path).read(); s = orig
        for e in edits: s = e(s)
        open(path, 'w').write(s)
        try:
            log = f'{OUT}/c{key}-lint.log'
            code = gradle(f':compose:{MOD[v]}:lintDebug', log=log)
            errs = [l for l in open(log) if l.startswith('e: ')]
            if code != 0 and errs:
                row = (vid, v, 'compile error', errs[0].strip()[:300])
            else:
                new = [i for i in lint_issues(v) if i not in base[v]]
                kind, detail = run_test(v, test, f'{OUT}/c{key}-test.log')
                lint = '; '.join(f'{i[0]} ({i[1]}): {i[2][:120]}' for i in new)
                if new: row = (vid, v, 'lint warning', lint + f' | test: {kind} {detail}')
                elif kind == 'crash': row = (vid, v, 'crash at runtime', detail)
                elif kind == 'fail': row = (vid, v, 'silent bug', detail)
                else: row = (vid, v, 'no visible harm', '')
        finally:
            open(path, 'w').write(orig)
        res.write('\t'.join(row) + '\n'); res.flush(); print('\t'.join(row), flush=True)

main()
