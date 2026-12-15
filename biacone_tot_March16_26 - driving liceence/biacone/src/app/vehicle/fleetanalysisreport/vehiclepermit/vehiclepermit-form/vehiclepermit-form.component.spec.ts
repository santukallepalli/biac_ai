import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehiclepermitFormComponent } from './vehiclepermit-form.component';

describe('VehiclepermitFormComponent', () => {
  let component: VehiclepermitFormComponent;
  let fixture: ComponentFixture<VehiclepermitFormComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehiclepermitFormComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehiclepermitFormComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
