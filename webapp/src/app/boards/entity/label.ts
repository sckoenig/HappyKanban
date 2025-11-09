export class Label {
  labelId: number
  name: string
  color: string
  boardId: number
  textColor: string

  constructor(id: number, name: string, color: string, boardId: number) {
    this.labelId = id;
    this.name = name;
    this.color = color;
    this.boardId = boardId;
    this.textColor = this.pickTextColorBasedOnBgColor(this.color)
  }

  static fromObject(obj: any): Label {
    return new Label(
      obj.id,
      obj.name,
      obj.color.hexCode,
      obj.board
    )
  }

  private pickTextColorBasedOnBgColor(bgColor:string) {
    let color = (bgColor.charAt(0) === '#') ? bgColor.substring(1, 7) : bgColor;
    let r = parseInt(color.substring(0, 2), 16); // hexToR
    let g = parseInt(color.substring(2, 4), 16); // hexToG
    let b = parseInt(color.substring(4, 6), 16); // hexToB
    let uicolors = [r / 255, g / 255, b / 255];
    let c = uicolors.map((col) => {
      if (col <= 0.03928) {
        return col / 12.92;
      }
      return Math.pow((col + 0.055) / 1.055, 2.4);
    });
    let L = (0.2126 * c[0]) + (0.7152 * c[1]) + (0.0722 * c[2]);
    return (L > 0.179) ? "#000000" : "#ffffff";
  }
}
