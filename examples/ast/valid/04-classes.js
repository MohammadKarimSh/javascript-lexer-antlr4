class Point extends Base {
  #x = 0;
  constructor(x) { super(); this.#x = x; }
  static make(x) { return new Point(x); }
  get x() { return this.#x; }
  set x(v) { this.#x = v; }
}
const Other = class {};
