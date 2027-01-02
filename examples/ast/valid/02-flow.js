outer: for (let i = 0; i < 5; i++) {
  if (!ready || i === 2) continue; else sum += i;
  while (ready) break outer;
}
for (;;) break;
for (const k in obj) debugger;
for (let item of items) log(item);
do { x--; } while (x);
switch (x) { case 1: break; default: ; case 2: debug(); }
try { throw x; } catch (e) { log(e); } finally { close(); }
