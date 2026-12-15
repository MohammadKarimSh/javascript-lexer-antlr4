// =====================================================
// 1. Function Declarations
// =====================================================

function greet(name) {
    name;
}

function add(a, b) {
    a + b;
}

function empty() {}

function* numbers() {
    1;
}

function configure(name, count = 10) {
    name;
}

// =====================================================
// 2. Function Expressions
// =====================================================

`Anonymous: ${function(a) {
    a;
}}`;

`Named: ${function calculate(a, b) {
    a + b;
}}`;

`Empty: ${function() {}}`;

`Default: ${function(a = 10) {
    a;
}}`;

`Nested: ${function outer(callback = function(x) {
    x;
}) {
    callback;
}}`;

// =====================================================
// 3. Arrow Functions
// =====================================================

`Single: ${x => x}`;

`Parenthesized: ${(x) => x + 1}`;

`Multiple: ${(a, b) => a + b}`;

`Empty: ${() => 10}`;

`Block: ${(x) => {
    x;
}}`;

`Async single: ${async x => x}`;

`Async multiple: ${async (x, y) => x + y}`;

`Nested: ${x => y => x + y}`;

// =====================================================
// 4. Async Functions
// =====================================================

async function load() {
    data;
}

async function* stream() {
    item;
}

`Anonymous: ${async function(x) {
    x;
}}`;

`Named: ${async function loadData(x) {
    x;
}}`;

`Async generator: ${async function* (x) {
    x;
}}`;

// =====================================================
// 5. Await and Yield
// =====================================================

async function calculate() {
    await loadData;
}

function* generate() {
    yield 10;
}

function* delegate() {
    yield* values;
}

function* emptyGenerator() {
    yield;
}

// =====================================================
// 6. IIFE
// =====================================================

(function() {
    10;
})();

(function(a, b) {
    a + b;
})(10, 20);

(function calculate(x) {
    x + 1;
})(5);

((x) => x + 1)(10);

((x, y) => x + y)(2, 3);

// =====================================================
// 7. Async IIFE
// =====================================================

(async function() {
    await data;
})();

(async function loadData(x) {
    await x;
})(data);

(async () => {
    await data;
})();

(async x => await x)(data);

// =====================================================
// 8. Higher-Order Functions
// =====================================================

process(callback);

process(x => x);

items.map(callback);

items.map(x => x);

items.filter(x => x);

process(function(x) {
    x;
});

process(async x => x);

items.map(async function(x) {
    await x;
});

process(a + b);

process(callback());

items.map(x => transform(x));

items.map(x => x + 1, fallback);

// =====================================================
// 9. Rest Parameters
// =====================================================

function collect(...items) {
    items;
}

function combine(first, second, ...rest) {
    first;
}

function configureRest(first, second = 10, ...rest) {
    rest;
}

`Function rest: ${function(...args) {
    args;
}}`;

`Arrow rest: ${(...items) => items}`;

function trailing(first, second,) {
    first;
}

// =====================================================
// 10. Destructuring Parameters
// =====================================================

function greetUser({name, age}) {
    name;
}

function calculatePair([first, second]) {
    first;
}

function processPair({name}, [first, second]) {
    name;
}

function configureUser({name} = settings) {
    name;
}

function nested({user: {name}, age}) {
    name;
}

function defaults({name = 10}, [first = 10]) {
    name;
}

function combined({user}, [first, second], ...rest) {
    user;
}

// Object and array rest
function objectRest({name, ...rest}) {
    name;
}

function arrayRest([first, ...remaining]) {
    first;
}

// Property alias
function alias({name: userName}) {
    userName;
}

// Array holes
function arrayHoles([first, , third]) {
    first;
}

// Nested destructuring
function nestedRest({user: {name}, ...other}) {
    name;
}

function nestedArray([first, [second, ...remaining]]) {
    first;
}

// Destructuring in arrow functions
`Arrow object: ${({name, ...rest}) => name}`;

`Arrow array: ${([first, , third]) => first}`;

// Rest parameter with destructuring
function restArray(...[first, second]) {
    first;
}

function restObject(...{name, age}) {
    name;
}

function restNested(...[first, [second, third]]) {
    first;
}

`Rest arrow: ${(...[first, second]) => first}`;

// =====================================================
// 11. Nested Function Contexts
// =====================================================

async function outer() {
    async function inner() {
        await data;
    }

    await anotherData;
}

function* generateOuter() {
    function* generateInner() {
        yield 10;
    }

    yield 20;
}

// =====================================================
// 12. Async Generators
// =====================================================

async function* processStream() {
    await data;
    yield data;
}

async function* processAnotherStream() {
    await loadData;
    yield* anotherStream;
}

`Async generator: ${async function* () {
    await data;
    yield data;
}}`;

