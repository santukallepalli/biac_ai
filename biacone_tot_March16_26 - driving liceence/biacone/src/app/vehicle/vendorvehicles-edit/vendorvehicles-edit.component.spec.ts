import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VendorvehiclesEditComponent } from './vendorvehicles-edit.component';

describe('VendorvehiclesEditComponent', () => {
  let component: VendorvehiclesEditComponent;
  let fixture: ComponentFixture<VendorvehiclesEditComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VendorvehiclesEditComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VendorvehiclesEditComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
