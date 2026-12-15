// Await outside async function
await data;

// Await inside normal function
function normalAwait() {
    await data;
}

// Yield outside generator
yield 10;

// Yield inside normal function
function normalYield() {
    yield 10;
}

// Await inside nested synchronous function
async function outerAwait() {
    function innerAwait() {
        await data;
    }
}

// Yield inside nested synchronous function
function* outerYield() {
    function innerYield() {
        yield 10;
    }
}

// Await inside normal arrow nested in async function
async function outerArrowAwait() {
    `Inner: ${x => await x}`;
}

// Yield inside normal arrow nested in generator
function* outerArrowYield() {
    `Inner: ${x => yield x}`;
}
