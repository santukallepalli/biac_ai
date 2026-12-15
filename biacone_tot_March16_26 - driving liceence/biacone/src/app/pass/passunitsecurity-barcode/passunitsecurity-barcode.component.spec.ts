import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { PassunitsecurityBarcodeComponent } from './passunitsecurity-barcode.component';

describe('PassunitsecurityBarcodeComponent', () => {
  let component: PassunitsecurityBarcodeComponent;
  let fixture: ComponentFixture<PassunitsecurityBarcodeComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ PassunitsecurityBarcodeComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PassunitsecurityBarcodeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
