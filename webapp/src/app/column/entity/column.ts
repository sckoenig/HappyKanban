export class Column {
  title:string
  position:number
  id:number
  constructor(id:number, title:string, position:number) {
    this.position = position
    this.title = title
    this.id = id
  }

  static fromObject(object: any): Column {
    return new Column(
      object.id,
      object.title,
      object.position
    );
  }
}
