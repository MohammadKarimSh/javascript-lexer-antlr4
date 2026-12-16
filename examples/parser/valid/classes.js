class Child extends Parent {
  #value = 1;
  constructor(x) { super(x); this.#value = x; }
  get value() { return this.#value; }
  set value(x) { this.#value = x; }
  static make(x) { return new Child(x); }
  read() { return super.read() + this.value; }
}
const Other = class extends Child {};
