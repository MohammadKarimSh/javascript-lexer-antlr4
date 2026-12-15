
// 1. if / else
if (x > 10) {
    console.log("Greater");
} else {
    console.log("Smaller");
}

// 2. if / else if / else
if (x > 10) {
    first();
} else if (x > 5) {
    second();
} else {
    third();
}

// 3. switch / case / default
switch (day) {
    case 1:
        console.log("Monday");
        break;
    case 2:
    case 3:
        console.log("Other day");
        break;
    default:
        console.log("Unknown");
}

// 4. for
for (let i = 0; i < 5; i++) {
    console.log(i);
}

// 5. for with multiple variables
for (let i = 0, j = 10; i < j; i++) {
    console.log(i);
}

// 6. for-in
for (let key in user) {
    console.log(key);
}

// 7. for-of
for (const item of items) {
    console.log(item);
}

// 8. while
while (x < 10) {
    x++;
}

// 9. do-while
do {
    x++;
} while (x < 10);

// 10. try / catch / finally
try {
    doSomething();
} catch (error) {
    console.log(error);
} finally {
    cleanup();
}

// 11. catch without parameter
try {
    doSomething();
} catch {
    handleError();
}

// 12. try / finally
try {
    doSomething();
} finally {
    cleanup();
}
