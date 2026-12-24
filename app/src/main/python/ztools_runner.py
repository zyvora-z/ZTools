import contextlib
import io
import traceback

def run_code(source):
    """Run user Python locally and capture output."""
    buffer = io.StringIO()
    namespace = {"__name__": "__main__"}
    try:
        with contextlib.redirect_stdout(buffer), contextlib.redirect_stderr(buffer):
            exec(compile(source, "<ztools>", "exec"), namespace, namespace)
    except Exception:
        traceback.print_exc(file=buffer)
    result = buffer.getvalue()
    return result if result else "(بدون خروجی)"
