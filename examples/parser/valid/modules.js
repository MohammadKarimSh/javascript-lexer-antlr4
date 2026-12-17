import "setup";
import main, {x, y as z} from "lib";
import * as utils from "utils";
export {x, z as y};
export {default as other} from "other";
export * from "more";
export * as tools from "tools";
export const url = import.meta.url;
export default class { load() { return import("./lazy.js"); } }
