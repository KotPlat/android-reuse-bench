"""M3 driver, View track. Usage: python3 mutate.py [baseline|run] [filter]
Applies one mutation at a time, runs lint (which compiles), then the one test
that shows the mistake, records the result in results.tsv, and restores the file."""
import os, re, subprocess, sys, json, time
ROOT = '/Users/ahmednobi/work/android-reuse-bench'
OUT = os.environ.get('M3_OUT', '/tmp/m3')
MOD = {'a': 'a-base-class', 'b': 'b-extensions', 'c': 'c-composition', 'd': 'd-mixins'}
def src(v, f): return f'views/{MOD[v]}/src/main/kotlin/io/github/kotplat/reusebench/views/{v}/screens/{f}'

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

LS = ['androidx.lifecycle.lifecycleScope', 'kotlinx.coroutines.launch']
SPLASH_OLD = '        installSplashScreen()\n        super.onCreate(savedInstanceState)\n'
SPLASH_NEW = '        super.onCreate(savedInstanceState)\n        installSplashScreen()\n'
T = dict(show='cardDetailsShowsTheBalance', stopped='cardDetailsDoesNotUpdateWhileStopped',
         collectors='pickerHasOneCollectorPerView', binding='pickerDropsItsBindingWithItsView',
         error='errorIsNotShownAgainAfterRotation', splash='splashReachesHome', opened='cardDetailsLogsScreenOpenedOnce')
D = 'CardDetailsActivity.kt'; P = 'CardPickerFragment.kt'; S = 'SplashActivity.kt'

M = [
 # V1 forget to set the content (A: no step)
 ('V1','b',D,[drop_line('        val binding = setContentBinding(ActivityCardDetailsBinding::inflate)\n')],'show'),
 ('V1','c',D,[drop_line('        setContentView(binding.root)\n')],'show'),
 ('V1','d',D,[drop_line('        setContentEdgeToEdge(binding.root)\n')],'show'),
 # V2 forget to collect state
 ('V2','a',D,[drop_block('    override fun observeState() {')],'show'),
 ('V2','b',D,[drop_block('        viewModel.uiState.collectOnStarted(this) { state ->')],'show'),
 ('V2','c',D,[drop_block('        viewModel.uiState\n', until='.launchIn(lifecycleScope)')],'show'),
 ('V2','d',D,[drop_block('        viewModel.uiState.collectOnStarted { state ->')],'show'),
 # V3 collect without lifecycle safety
 ('V3','a',D,[unsafe_collect('viewModel.uiState.collectOnStarted { state ->','lifecycleScope.launch { viewModel.uiState.collect { state ->'), add_imports(*LS)],'stopped'),
 ('V3','b',D,[unsafe_collect('viewModel.uiState.collectOnStarted(this) { state ->','lifecycleScope.launch { viewModel.uiState.collect { state ->'), add_imports(*LS)],'stopped'),
 ('V3','c',D,[drop_line('            .flowWithLifecycle(lifecycle)\n')],'stopped'),
 ('V3','d',D,[unsafe_collect('viewModel.uiState.collectOnStarted { state ->','lifecycleScope.launch { viewModel.uiState.collect { state ->'), add_imports(*LS)],'stopped'),
 # V4 Fragment collects with the Fragment's lifecycle (A: no step)
 ('V4','b',P,[replace('collectOnViewStarted(this)','collectOnStarted(this)'), add_imports('io.github.kotplat.reusebench.views.b.reuse.collectOnStarted')],'collectors'),
 ('V4','c',P,[replace('.flowWithLifecycle(viewLifecycleOwner.lifecycle)','.flowWithLifecycle(lifecycle)'), replace('.launchIn(viewLifecycleOwner.lifecycleScope)','.launchIn(lifecycleScope)')],'collectors'),
 ('V4','d',P,[replace('Fragment(), CollectsViewState {','Fragment(), CollectsState {'), replace('collectOnViewStarted {','collectOnStarted {'), add_imports('io.github.kotplat.reusebench.views.d.reuse.CollectsState')],'collectors'),
 # V5 Fragment keeps its binding (A, B, C: no step)
 ('V5','d',P,[drop_line('        _binding = null\n')],'binding'),
 # V6 forget to mark the error as shown
 ('V6','a',D,[replace('renderError(state.errorMessage, viewModel::errorShown)','renderError(state.errorMessage)')],'error'),
 ('V6','b',D,[drop_line('                viewModel.errorShown()\n')],'error'),
 ('V6','c',D,[drop_line('                    viewModel.errorShown()\n')],'error'),
 ('V6','d',D,[drop_line('                viewModel.errorShown()\n')],'error'),
 # V7 splash after super.onCreate (identical in all four)
 *[('V7',v,S,[replace(SPLASH_OLD,SPLASH_NEW)],'splash') for v in 'abcd'],
 # V8 onCreate without super
 ('V8','a',D,[replace('    override fun setupViews(savedInstanceState: Bundle?) {','    override fun onCreate(savedInstanceState: Bundle?) {\n        title = "Card"\n    }\n\n    override fun setupViews(savedInstanceState: Bundle?) {')],'show'),
 *[('V8',v,D,[drop_line('        super.onCreate(savedInstanceState)\n')],'show') for v in 'bcd'],
 # V9 forget "screen opened"
 ('V9','a',D,[drop_line('    override val analyticsName = "card_details"\n')],'opened'),
 ('V9','b',D,[drop_line('        analytics.screenOpened("card_details", savedInstanceState)\n')],'opened'),
 ('V9','c',D,[drop_line('        lifecycle.addObserver(LogScreenOpened(analytics, "card_details", savedInstanceState))\n')],'opened'),
 ('V9','d',D,[drop_line('        trackOpened(savedInstanceState)\n')],'opened'),
]

def gradle(*args, log):
    with open(log, 'w') as fh:
        return subprocess.run(['./gradlew', '--max-workers=2', '-q', *args], cwd=ROOT, stdout=fh, stderr=subprocess.STDOUT).returncode

def lint_issues(v):
    p = f'{ROOT}/views/{MOD[v]}/build/reports/lint-results-debug.xml'
    s = open(p).read()
    out = []
    for m in re.finditer(r'<issue\s+id="([^"]+)"[^>]*?message="([^"]*)"(.*?)</issue>', s, re.S):
        loc = re.search(r'file="([^"]+)"(?:\s+line="(\d+)")?', m.group(3))
        out.append((m.group(1), os.path.basename(loc.group(1)) if loc else '', m.group(2)))
    return out

def run_test(v, test, log):
    cls = f'io.github.kotplat.reusebench.views.{v}.SafetyTest#{T[test]}'
    code = gradle(f':views:{MOD[v]}:connectedDebugAndroidTest', f'-Pandroid.testInstrumentationRunnerArguments.class={cls}', log=log)
    text = open(log).read()
    if code == 0: return 'pass', ''
    if re.search(r'Process crashed|crashed', text, re.I): kind = 'crash'
    else: kind = 'fail'
    xml = sorted([os.path.join(dp, f) for dp, _, fs in os.walk(f'{ROOT}/views/{MOD[v]}/build/outputs/androidTest-results') for f in fs if f.endswith('.xml')], key=os.path.getmtime)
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
            gradle(f':views:{MOD[v]}:lintDebug', log=f'{OUT}/lint-base-{v}.log'); base[v] = lint_issues(v)
            print(v, len(base[v]), 'baseline lint issues', flush=True)
        json.dump(base, open(f'{OUT}/lint-base.json', 'w'), indent=1); return
    base = {k: [tuple(x) for x in vals] for k, vals in json.load(open(f'{OUT}/lint-base.json')).items()}
    res = open(f'{OUT}/results.tsv', 'a')
    for vid, v, f, edits, test in M:
        key = f'{vid}{v}'
        if flt and not key.startswith(flt) and vid != flt: continue
        path = f'{ROOT}/{src(v, f)}'; orig = open(path).read(); s = orig
        for e in edits: s = e(s)
        open(path, 'w').write(s)
        try:
            log = f'{OUT}/{key}-lint.log'
            code = gradle(f':views:{MOD[v]}:lintDebug', log=log)
            errs = [l for l in open(log) if l.startswith('e: ')]
            if code != 0 and errs:
                row = (vid, v, 'compile error', errs[0].strip()[:300])
            else:
                new = [i for i in lint_issues(v) if i not in base[v]]
                kind, detail = run_test(v, test, f'{OUT}/{key}-test.log')
                lint = '; '.join(f'{i[0]} ({i[1]}): {i[2][:120]}' for i in new)
                if new: row = (vid, v, 'lint warning', lint + f' | test: {kind} {detail}')
                elif kind == 'crash': row = (vid, v, 'crash at runtime', detail)
                elif kind == 'fail': row = (vid, v, 'silent bug', detail)
                else: row = (vid, v, 'no visible harm', '')
        finally:
            open(path, 'w').write(orig)
        res.write('\t'.join(row) + '\n'); res.flush(); print('\t'.join(row), flush=True)

main()
