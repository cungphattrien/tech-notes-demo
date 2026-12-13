// An example of code that AI (or a beginner) often writes, but Node cannot run in strip-only mode.
class Store {
  constructor(private ttl: number) {}
  get() {
    return this.ttl;
  }
}
enum Level {
  Low,
  High,
}
console.log(new Store(5).get(), Level.High);
