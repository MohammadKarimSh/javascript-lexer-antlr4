
// 1. if without condition
if () {
    console.log("Error");
}

// 2. if without closing parenthesis
if (x > 5 {
    console.log("Error");
}

// 3. switch without colon
switch (value) {
    case 1
        break;
}

// 4. for missing semicolon
for (let i = 0 i < 5; i++) {
    console.log(i);
}

// 5. for missing closing parenthesis
for (let i = 0; i < 5; i++ {
    console.log(i);
}

// 6. while without condition
while () {
    x++;
}

// 7. do-while without condition
do {
    x++;
} while ();

// 8. try without catch or finally
try {
    doSomething();
}

// 9. catch without try
catch (error) {
    handle(error);
}

// 10. finally without try
finally {
    cleanup();
}
