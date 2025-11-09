import {Component, Inject, OnInit} from '@angular/core';
import {Color, ColorPickerControl} from "@iplab/ngx-color-picker";
import {MAT_DIALOG_DATA} from "@angular/material/dialog";


@Component({
  selector: 'app-color-picker-dialog',
  templateUrl: './color-picker-dialog.component.html',
  styleUrls: ['./color-picker-dialog.component.scss']
})
export class ColorPickerDialogComponent implements OnInit {

  constructor(
    @Inject(MAT_DIALOG_DATA) public data: ColorPickerDialogData,
  ) { }

  private colorPalette = ["#DBE7C2", "#E4EABA", "#FBEDC0", "#FFE1C6","#E0CCC1","#FBC2C2", "#DACFEC", "#BFE6EF", "#C3DDF5", "#BDDBCD", "#D9D9D9"];
  colorControl = new ColorPickerControl().hideAlphaChannel().setColorPresets(this.colorPalette);

  ngOnInit(): void {
    this.data.out.color = this.data.in.toHexString()
    this.colorControl.setValueFrom(this.data.in)
    this.colorControl.valueChanges.subscribe((value: Color) => this.data.out.color = value.toHexString());
  }

}
export type ColorPickerDialogData = {in: Color, out: {color: string}}
