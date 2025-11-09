import {Component, ElementRef, HostBinding, Inject, OnInit, ViewChild} from '@angular/core';
import {getLocalization, Localization} from "../../../localization";
import {MAT_DIALOG_DATA, MatDialog, MatDialogRef} from "@angular/material/dialog";
import {Label} from "../../entity/label";
import {SimpleInputDialogData} from "../../../general/simple-input-dialog/simple-input-dialog.component";
import {Color, ColorPickerControl} from "@iplab/ngx-color-picker";
import {ColorPickerDialogComponent, ColorPickerDialogData} from "./color-picker-dialog/color-picker-dialog.component";
import {YesNoDialogComponent, YesNoDialogData} from "../../../general/yes-no-dialog/yes-no-dialog.component";
import {LabelService} from "../../services/api/label.service";

const DEFAULT_LABEL_COLOR = "#ABB582"

@Component({
  selector: 'app-update-label',
  templateUrl: './update-label.component.html',
  styleUrls: ['./update-label.component.scss']
})
export class UpdateLabelComponent implements OnInit {

  local: Localization = getLocalization()
  inputDialogData: SimpleInputDialogData
  @ViewChild("colorPicker") colorPicker?: ElementRef<HTMLDivElement>

  constructor(
    @Inject(MAT_DIALOG_DATA) public data: CreateOrUpdateLabelDialogData,
    private dialogRef: MatDialogRef<UpdateLabelComponent>,
    private dialog: MatDialog,
    private labelService: LabelService
  ) {
    this.inputDialogData = {
      value: this.data.in.label?.name || "",
      label: this.local.labelName,
      title: data.isEdit ? this.local.editLabelTitle : this.local.createLabelTitle,
      validValue: "notEmpty",
      maxLength: 30,
      action: this.local.save,
      placeholder: this.local.enterLabelName,
    }
    this.data.out.color = this.data.in.label?.color || DEFAULT_LABEL_COLOR
  }

  colorControl = new ColorPickerControl().hideAlphaChannel();

  ngOnInit(): void {
  }


  public showColorPicker() {
    let rect = this.colorPicker!.nativeElement.getBoundingClientRect()
    this.dialog.open(ColorPickerDialogComponent, {
      data: {
        in: Color.from(this.data.in.label?.color || DEFAULT_LABEL_COLOR),
        out: this.data.out
      } as ColorPickerDialogData,
      position: {
        top: rect.y + rect.height + "px",
        left: rect.x + rect.width + "px"
      }
    })
  }

  @HostBinding('style.background-color')
  public get background(): string {
    return this.colorControl.value.toHexString();
  }

  delete() {
    this.dialogRef.close(undefined)
    let deleteDialog = this.dialog.open(YesNoDialogComponent, {
      data: {
        title: this.local.deleteLabel_title,
        content: this.local.deleteLabel_content,
        no: this.local.cancel,
        yes: this.local.delete
      } as YesNoDialogData
    })
    deleteDialog.afterClosed().subscribe(confirmed => {
      if (confirmed) {
        this.labelService.deleteLabel(this.data.in.label!)
      }
    })
  }
}

export type CreateOrUpdateLabelDialogData = {
  isEdit: boolean,
  out: { color: string },
  in: { label: Label | undefined }
}


