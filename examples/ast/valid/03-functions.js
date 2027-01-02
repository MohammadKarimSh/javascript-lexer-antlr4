async function load(url) { return await fetch(url); }
const run = async (x = 1, ...args) => await api?.send(x, ...args);
const select = x => x ? x[0] : null;
const gen = function* () { yield 1; };
let [first,,...rest] = [true,,...items];
let {name: n, age = 5, ...other} = user;
const data = {n, [key]: age, ...other};
log(`Hello ${n}`, (a, b));
