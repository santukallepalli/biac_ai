import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehiclePassrequestComponent } from './vehicle-passrequest.component';

describe('VehiclePassrequestComponent', () => {
  let component: VehiclePassrequestComponent;
  let fixture: ComponentFixture<VehiclePassrequestComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehiclePassrequestComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehiclePassrequestComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
