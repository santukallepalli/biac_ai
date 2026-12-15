import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehiclePassapprovalComponent } from './vehicle-passapproval.component';

describe('VehiclePassapprovalComponent', () => {
  let component: VehiclePassapprovalComponent;
  let fixture: ComponentFixture<VehiclePassapprovalComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehiclePassapprovalComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehiclePassapprovalComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
