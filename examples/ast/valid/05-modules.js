import main, {read as get} from "lib";
import * as tools from "util";
export const path = import.meta.url;
export { get as read };
export * from "other";
export default () => import("lazy");
