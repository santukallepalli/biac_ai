import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehiclePassgenerationComponent } from './vehicle-passgeneration.component';

describe('VehiclePassgenerationComponent', () => {
  let component: VehiclePassgenerationComponent;
  let fixture: ComponentFixture<VehiclePassgenerationComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehiclePassgenerationComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehiclePassgenerationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
