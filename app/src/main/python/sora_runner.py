import contextlib
import io
import os
import sys
import threading
import time
import traceback

_lock = threading.Lock()


def run(code, workdir, timeout=30, limit=8000):
    """Exécute un script et renvoie ce qu'il a affiché."""
    if not _lock.acquire(blocking=False):
        return "Un script Python est déjà en cours."
    output = io.StringIO()
    deadline = time.monotonic() + timeout

    def watch(frame, event, arg):
        if time.monotonic() > deadline:
            raise TimeoutError("délai dépassé")
        return watch

    try:
        os.chdir(workdir)
        with contextlib.redirect_stdout(output), contextlib.redirect_stderr(output):
            try:
                sys.settrace(watch)
                exec(compile(code, "<sora>", "exec"), {"__name__": "__main__"})
            except BaseException:
                sys.settrace(None)
                traceback.print_exc()
            finally:
                sys.settrace(None)
    finally:
        _lock.release()
    return output.getvalue()[-limit:]
