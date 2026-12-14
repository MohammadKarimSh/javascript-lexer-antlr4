// if / else
if (x > 5) {
    console.log("big");
} else {
    console.log("small");
}

// switch
switch (day) {
    case 1:
        console.log("Monday");
        break;
    case 2:
        console.log("Tuesday");
        break;
    default:
        console.log("Other");
}

// for
for (let i = 0; i < 5; i++) {
    console.log(i);
}

// for-in
for (let key in object) {
    console.log(key);
}

// for-of
for (let item of items) {
    console.log(item);
}

// while
while (x < 10) {
    x++;
}

// do-while
do {
    x--;
} while (x > 0);

// try / catch / finally
try {
    doSomething();
} catch (error) {
    console.log(error);
} finally {
    cleanup();
}